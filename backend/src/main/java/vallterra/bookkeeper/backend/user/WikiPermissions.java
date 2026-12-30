package vallterra.bookkeeper.backend.user;

import org.apache.commons.lang3.Strings;

import java.util.List;

public record WikiPermissions(
        List<String> view,
        List<String> edit
) {

    public boolean canView(String path) {
        return matches(view, path);
    }

    public boolean canEdit(String path) {
        return matches(edit, path);
    }

    // The existing Casbin model uses keyMatch, with everything after the first star ignored.
    private boolean matches(List<String> patterns, String path) {
        for (var pattern : patterns) {
            var star = pattern.indexOf('*');
            var matches = star < 0
                    ? Strings.CS.equals(path, pattern)
                    : Strings.CS.startsWith(path, pattern.substring(0, star));
            if (matches) {
                return true;
            }
        }

        return false;
    }

}
