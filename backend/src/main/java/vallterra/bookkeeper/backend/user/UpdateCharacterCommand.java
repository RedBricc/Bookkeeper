package vallterra.bookkeeper.backend.user;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.BindParam;

public record UpdateCharacterCommand(
        @NotNull(message = "Select a character.")
        Integer id,

        @Nullable
        @BindParam("character")
        String slug,

        @Nullable
        String name,

        @Nullable
        String shortName,

        @Nullable
        String race,

        @Nullable
        @BindParam("class")
        String mainClass,

        @Nullable
        Integer level,

        @Nullable
        Integer speed,

        @Nullable
        Integer armorClass,

        @Nullable
        Integer initiative,

        @Nullable
        Integer passivePerception,

        @Nullable
        Integer passiveInsight,

        @Nullable
        String languages,

        @Nullable
        String tools,

        @Nullable
        Integer xp,

        @Nullable
        String bio,

        @Nullable
        Integer points
) {
}
