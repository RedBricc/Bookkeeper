package vallterra.wiki.notes;

import com.github.benmanes.caffeine.cache.Cache;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.Strings;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import vallterra.bookkeeper.backend.user.WikiViewer;
import vallterra.wiki.security.WikiIdentity;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Predicate;

@Component
@RequiredArgsConstructor
public class WikiNavigationCache {

    private final WikiNoteService wikiNoteService;
    private final CaffeineCacheManager caffeineCacheManager;

    private final Map<SseEmitter, WikiNavigation> subscribers = new ConcurrentHashMap<>();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private volatile boolean connected;

    public boolean isEnabled() {
        // Never publish uncommitted changes or reuse entries while notifications are unavailable.
        return connected && (!TransactionSynchronizationManager.isActualTransactionActive()
                || TransactionSynchronizationManager.isCurrentTransactionReadOnly());
    }

    public WikiNavigation get(WikiIdentity identity) {
        // An eviction must also see any load that started before the change committed.
        lock.readLock().lock();
        try {
            return wikiNoteService.navigation(identity);
        } finally {
            lock.readLock().unlock();
        }
    }

    public SseEmitter subscribe(WikiIdentity identity, Duration lifetime) throws IOException {
        var emitter = new SseEmitter(lifetime.toMillis());
        emitter.onTimeout(emitter::complete);
        emitter.onCompletion(() -> subscribers.remove(emitter));
        lock.readLock().lock();
        try {
            if (!isEnabled() || lifetime.toMillis() <= 0) {
                emitter.complete();

                return emitter;
            }

            var navigation = wikiNoteService.navigation(identity);
            emitter.send(navigation.getVersion() + ":" + lifetime.toMillis());
            subscribers.put(emitter, navigation);
        } finally {
            lock.readLock().unlock();
        }

        return emitter;
    }

    void connected() {
        connected = true;
    }

    void disconnected(boolean isShuttingDown) {
        connected = false;
        invalidate(_ -> true, isShuttingDown ? InvalidationType.SHUTDOWN : InvalidationType.VIEWER);
    }

    void onChange(String channel, String value) {
        Predicate<WikiViewer> affected = switch (channel) {
            case "wiki_account" -> viewer -> Objects.equals(viewer.account().id(), Integer.valueOf(value));
            case "wiki_preferences" -> viewer -> Objects.equals(viewer.account().vallterraUserId(), Integer.valueOf(value));
            case "wiki_subject" -> viewer -> viewer.account().subjects().contains(value);
            case "wiki_guest" -> viewer -> !viewer.account().isLoggedIn()
                    || viewer.character() == null
                    || !viewer.characters().contains(viewer.character());
            default -> _ -> true;
        };

        invalidate(affected, Strings.CS.equals(channel, "wiki_guild") ? InvalidationType.GUILD : InvalidationType.VIEWER);
    }

    private void invalidate(Predicate<WikiViewer> affected, InvalidationType type) {
        var isGuildOnly = type == InvalidationType.GUILD;
        var clients = new ArrayList<SseEmitter>();
        lock.writeLock().lock();
        try {
            var cache = Objects.requireNonNull(caffeineCacheManager.getCache("wikiNavigation"));
            var entries = (Cache<?, ?>) cache.getNativeCache();
            entries.asMap().forEach((identity, value) -> {
                var navigation = (WikiNavigation) value;
                if (isGuildOnly) {
                    navigation.invalidateGuild();
                } else if (affected.test(navigation.getViewer())) {
                    cache.evictIfPresent(identity);
                }
            });
            subscribers.forEach((emitter, navigation) -> {
                if (isGuildOnly ? navigation.getPermissions().canView(WikiNavigation.GUILD) : affected.test(navigation.getViewer())) {
                    clients.add(emitter);
                }
            });
        } finally {
            lock.writeLock().unlock();
        }

        for (var client : clients) {
            // A reset would reload the tab while the replacement server is still starting.
            if (type != InvalidationType.SHUTDOWN) {
                send(client, isGuildOnly ? WikiNavigation.GUILD : "reset");
            }
            if (!isGuildOnly && subscribers.remove(client) != null) {
                client.complete();
            }
        }
    }

    void heartbeat() {
        subscribers.keySet().forEach(client -> send(client, "ping"));
    }

    private void send(SseEmitter emitter, String message) {
        try {
            emitter.send(message);
        } catch (IOException | IllegalStateException _) {
            // The browser has closed the stream. The servlet container handles completion.
            subscribers.remove(emitter);
        }
    }

    private enum InvalidationType {
        VIEWER,
        GUILD,
        SHUTDOWN
    }

}
