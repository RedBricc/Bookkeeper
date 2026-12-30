package vallterra.wiki.security;

import jakarta.annotation.Nullable;

public record WikiIdentity(
        @Nullable
        Integer userId,

        @Nullable
        Integer characterId
) {

    public static final WikiIdentity GUEST = new WikiIdentity(null, null);

}
