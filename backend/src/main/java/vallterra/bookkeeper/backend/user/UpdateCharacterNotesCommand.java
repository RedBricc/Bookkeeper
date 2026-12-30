package vallterra.bookkeeper.backend.user;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.BindParam;

public record UpdateCharacterNotesCommand(
        @NotNull(message = "Select a character.")
        Integer id,

        @Nullable
        @BindParam("character")
        String slug,

        @Nullable
        String characterNotes
) {
}
