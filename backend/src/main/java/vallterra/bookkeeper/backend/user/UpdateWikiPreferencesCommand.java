package vallterra.bookkeeper.backend.user;

import jakarta.validation.constraints.NotNull;

public record UpdateWikiPreferencesCommand(
        @NotNull
        Boolean prefersDark,

        @NotNull
        Boolean prefersLarge
) {
}
