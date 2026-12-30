package vallterra.wiki.notes;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.postgresql.PGConnection;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.datasource.SimpleDriverDataSource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Component
@RequiredArgsConstructor
public class WikiNavigationScheduler {

    private static final long HEARTBEAT_NANOS = Duration.ofSeconds(15).toNanos();

    private final DataSourceProperties dataSourceProperties;
    private final WikiNavigationCache wikiNavigationCache;
    private final AtomicBoolean listening = new AtomicBoolean();
    private volatile boolean running = true;

    @EventListener(ContextClosedEvent.class)
    public void stop() {
        running = false;
    }

    // Fixed rate keeps the blocking listener off Spring's single scheduling thread.
    @Scheduled(fixedRate = 1000)
    public void listen() {
        if (!running || !listening.compareAndSet(false, true)) {
            return;
        }

        try {
            receiveChanges();
        } catch (SQLException error) {
            log.error("Wiki navigation notifications disconnected", error);
        } finally {
            wikiNavigationCache.disconnected(!running);
            listening.set(false);
        }
    }

    private void receiveChanges() throws SQLException {
        // LISTEN belongs to a physical PostgreSQL session. Keep it outside the request pool.
        var dataSource = dataSourceProperties.initializeDataSourceBuilder().type(SimpleDriverDataSource.class).build();
        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement()) {
            statement.execute("listen wiki_account; listen wiki_preferences; listen wiki_subject; listen wiki_guest; listen wiki_guild; listen wiki_reset");
            var postgres = connection.unwrap(PGConnection.class);
            wikiNavigationCache.connected();
            var heartbeat = System.nanoTime();
            while (running) {
                for (var change : postgres.getNotifications(1000)) {
                    wikiNavigationCache.onChange(change.getName(), change.getParameter());
                }

                if (System.nanoTime() - heartbeat >= HEARTBEAT_NANOS) {
                    wikiNavigationCache.heartbeat();
                    heartbeat = System.nanoTime();
                }
            }
        }
    }

}
