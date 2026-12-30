package vallterra.bookkeeper.backend.user.impl;

import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vallterra.bookkeeper.backend.user.CharacterRepository;
import vallterra.bookkeeper.backend.user.UpdateWikiPreferencesCommand;
import vallterra.bookkeeper.backend.user.VallterraUserRepository;
import vallterra.bookkeeper.backend.user.WikiAccount;
import vallterra.bookkeeper.backend.user.WikiCharacter;
import vallterra.bookkeeper.backend.user.WikiPermissionRepository;
import vallterra.bookkeeper.backend.user.WikiUserRepository;
import vallterra.bookkeeper.backend.user.WikiUserService;
import vallterra.bookkeeper.backend.user.WikiViewer;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WikiUserServiceImpl implements WikiUserService {

    private final WikiUserRepository wikiUserRepository;
    private final CharacterRepository characterRepository;
    private final VallterraUserRepository vallterraUserRepository;
    private final WikiPermissionRepository wikiPermissionRepository;

    @Override
    @Transactional(readOnly = true)
    public WikiViewer getViewer(@Nullable Integer userId, @Nullable Integer selectedCharacterId) {
        var account = Optional.ofNullable(userId)
                .flatMap(wikiUserRepository::findAccountById)
                .or(wikiUserRepository::findGuest)
                .orElseGet(WikiAccount::anonymous);
        var characters = account.id() == null
                ? List.<WikiCharacter>of()
                : characterRepository.findByWikiUserId(account.id());

        return new WikiViewer(
                account,
                currentCharacter(
                        account,
                        characters,
                        selectedCharacterId
                ),
                characters
        );
    }

    @Nullable
    private WikiCharacter currentCharacter(WikiAccount account,
                                           List<WikiCharacter> characters,
                                           @Nullable Integer selectedCharacterId) {
        if (characters.size() == 1) {
            return characters.getFirst();
        }

        if (!account.isLoggedIn()) {
            return characters.isEmpty() ? null : characters.getLast();
        }

        return characters.stream()
                .filter(character -> character.id().equals(selectedCharacterId))
                .findFirst()
                .or(characterRepository::findLatestGuest)
                .orElse(null);
    }

    @Override
    public WikiCharacter selectCharacter(WikiViewer viewer, Integer characterId) {
        if (!viewer.account().isLoggedIn()) {
            throw new AccessDeniedException("Log in to select a character.");
        }

        return viewer.characters().stream()
                .filter(character -> character.id().equals(characterId))
                .findFirst()
                .orElseThrow(() -> new AccessDeniedException("Select one of your characters."));
    }

    @Override
    @Transactional(readOnly = true)
    public void checkSettingsAccess(WikiAccount account) {
        if (!wikiPermissionRepository.findBySubjects(account.subjects()).canView("/settings")) {
            throw new AccessDeniedException("You cannot view these settings.");
        }
    }

    @Override
    @Transactional
    public void updatePreferences(WikiAccount account, UpdateWikiPreferencesCommand command) {
        if (account.vallterraUserId() == null
                || !wikiPermissionRepository.findBySubjects(account.subjects()).canEdit("/settings/update")) {
            throw new AccessDeniedException("You cannot change these settings.");
        }

        var user = vallterraUserRepository.getById(account.vallterraUserId());
        user.setPrefersDark(command.prefersDark());
        if (account.canUseLargeText()) {
            user.setPrefersLarge(command.prefersLarge());
        }

        vallterraUserRepository.save(user);
    }

}
