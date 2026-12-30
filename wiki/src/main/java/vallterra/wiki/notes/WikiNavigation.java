package vallterra.wiki.notes;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import vallterra.bookkeeper.backend.user.WikiPermissions;
import vallterra.bookkeeper.backend.user.WikiViewer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

@Getter
@RequiredArgsConstructor
public final class WikiNavigation {

    public static final String GUILD = "/notes/vallterra/grendoor/eldoor/organizations/AshenlightGuild.md";

    private final WikiViewer viewer;
    private final WikiPermissions permissions;
    private final String version = UUID.randomUUID().toString();

    @Getter(AccessLevel.NONE)
    private final Map<String, WikiNote> notes = new ConcurrentHashMap<>();

    public WikiNote note(String path, Function<String, WikiNote> render) {
        return notes.computeIfAbsent(path, render);
    }

    public void invalidateGuild() {
        notes.remove(GUILD);
    }

}
