package vallterra.bookkeeper.backend.adventure;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;

public record UpdateAdventureNotesCommand(
        @NotNull(message = "Choose a character adventure.")
        Integer characterAdventureId,

        @Nullable
        String characterAdventureNotes
) {
}
