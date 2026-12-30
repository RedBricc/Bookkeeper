package vallterra.bookkeeper.backend.adventure;

import jakarta.annotation.Nullable;

public record AdventurePartyMember(
        Integer adventureId,

        Integer characterId,

        String name,

        @Nullable
        String slug
) {
}
