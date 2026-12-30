package vallterra.bookkeeper.backend.user;

import jakarta.annotation.Nullable;
import org.apache.commons.lang3.Strings;

import java.util.HashSet;
import java.util.Set;

public record WikiAccount(
        @Nullable
        Integer id,

        @Nullable
        Integer vallterraUserId,

        String username,

        Set<String> roles,

        boolean prefersDark,

        boolean prefersLarge,

        boolean allowLarge
) {

    public static final String GUEST = "Guest";

    public static WikiAccount anonymous() {
        return new WikiAccount(
                null,
                null,
                GUEST,
                Set.of(),
                true,
                false,
                false
        );
    }

    public boolean isLoggedIn() {
        return !Strings.CS.equals(username, GUEST);
    }

    public boolean isAdmin() {
        return isLoggedIn() && roles.contains("Admin");
    }

    public boolean canUseLargeText() {
        return allowLarge || isAdmin();
    }

    public Set<String> subjects() {
        var subjects = new HashSet<>(roles);
        subjects.add(username);
        subjects.add(GUEST);

        return subjects;
    }

}
