package vallterra.bookkeeper.backend.user;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

@Validated
public interface WikiUserService {

    WikiViewer getViewer(@Nullable Integer userId, @Nullable Integer selectedCharacterId);

    WikiCharacter selectCharacter(@NotNull WikiViewer viewer, @NotNull Integer characterId);

    void checkSettingsAccess(@NotNull WikiAccount account);

    void updatePreferences(@NotNull WikiAccount account, @Valid @NotNull UpdateWikiPreferencesCommand command);

}
