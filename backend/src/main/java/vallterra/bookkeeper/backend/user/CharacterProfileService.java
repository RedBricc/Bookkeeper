package vallterra.bookkeeper.backend.user;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

@Validated
public interface CharacterProfileService {

    CharacterProfile getProfile(@NotNull WikiViewer viewer, @Nullable String slug);

    void updateCharacter(@NotNull WikiViewer viewer, @Valid @NotNull UpdateCharacterCommand command, @Nullable byte[] image);

    void updateNotes(@NotNull WikiViewer viewer, @Valid @NotNull UpdateCharacterNotesCommand command);

}
