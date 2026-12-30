package vallterra.bookkeeper.backend.adventure;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import vallterra.bookkeeper.backend.user.WikiViewer;

@Validated
public interface AdventureService {

    AdventureDetails getAdventure(@NotNull WikiViewer viewer, @NotNull String slug, boolean isEditing);

    void updateAdventure(@NotNull WikiViewer viewer, @NotNull @Valid UpdateAdventureCommand command, @Nullable byte[] map);

    void updateNotes(@NotNull WikiViewer viewer, @NotNull @Valid UpdateAdventureNotesCommand command);

}
