package vallterra.bookkeeper.backend.user;

import jakarta.annotation.Nullable;

public record WikiCharacter(
        Integer id,

        String name,

        String shortName,

        @Nullable
        String slug,

        @Nullable
        String image
) {
}
