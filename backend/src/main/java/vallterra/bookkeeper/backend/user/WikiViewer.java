package vallterra.bookkeeper.backend.user;

import jakarta.annotation.Nullable;
import org.jooq.generated.tables.pojos.Character;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

public record WikiViewer(
        WikiAccount account,

        @Nullable
        WikiCharacter character,

        List<WikiCharacter> characters
) {

    public boolean needsSelection() {
        return account.isLoggedIn()
                && !(account.isAdmin() && characters.isEmpty())
                && ownedCharacter().isEmpty();
    }

    private Optional<WikiCharacter> ownedCharacter() {
        return Optional.ofNullable(character).filter(characters::contains);
    }

    public Optional<Integer> selectedCharacterId() {
        return isPlayer() ? ownedCharacter().map(WikiCharacter::id) : Optional.empty();
    }

    private boolean isPlayer() {
        return account.isLoggedIn() && !account.roles().contains(WikiAccount.GUEST);
    }

    public boolean canEdit(Character target) {
        return account.isAdmin()
                || (isPlayer() && target.getWikiUserId() != null && target.getWikiUserId().equals(account.id()));
    }

    public void requireAdmin() {
        if (!account.isAdmin()) {
            throw new WikiAdminRequiredException();
        }
    }

    public void requireOwner(Character target) {
        if (!canEdit(target)) {
            throw new AccessDeniedException("You cannot edit this character.");
        }
    }

}
