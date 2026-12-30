package vallterra.bookkeeper.backend.user.impl;

import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.jooq.generated.tables.pojos.Character;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vallterra.bookkeeper.backend.adventure.AdventurePartyMember;
import vallterra.bookkeeper.backend.adventure.CharacterActivity;
import vallterra.bookkeeper.backend.adventure.CharacterAdventureRepository;
import vallterra.bookkeeper.backend.image.WikiImageService;
import vallterra.bookkeeper.backend.image.WikiImageType;
import vallterra.bookkeeper.backend.user.CharacterMapper;
import vallterra.bookkeeper.backend.user.CharacterProfile;
import vallterra.bookkeeper.backend.user.CharacterProfileService;
import vallterra.bookkeeper.backend.user.CharacterRepository;
import vallterra.bookkeeper.backend.user.UpdateCharacterCommand;
import vallterra.bookkeeper.backend.user.UpdateCharacterNotesCommand;
import vallterra.bookkeeper.backend.user.WikiViewer;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CharacterProfileServiceImpl implements CharacterProfileService {

    private final CharacterRepository characterRepository;
    private final CharacterAdventureRepository characterAdventureRepository;
    private final CharacterMapper characterMapper;
    private final WikiImageService wikiImageService;

    @Override
    @Transactional(readOnly = true)
    public CharacterProfile getProfile(WikiViewer viewer, @Nullable String slug) {
        var target = StringUtils.isNotEmpty(slug)
                ? characterRepository.findBySlug(slug)
                : Optional.ofNullable(viewer.character()).flatMap(character -> characterRepository.findById(character.id()));
        var character = target.orElseThrow(() -> new NoSuchElementException("Character not found"));
        var canEdit = viewer.canEdit(character);
        if (!canEdit) {
            character.setNotes("Nice try");
        }

        var activity = characterAdventureRepository.findActivity(
                character.getId(),
                viewer.account().isAdmin(),
                canEdit
        );
        var parties = canEdit ? Map.<Integer, List<AdventurePartyMember>>of() : parties(activity);

        return new CharacterProfile(
                character,
                canEdit,
                activity,
                parties
        );
    }

    private Map<Integer, List<AdventurePartyMember>> parties(List<CharacterActivity> activity) {
        var adventureIds = activity.stream().map(CharacterActivity::adventureId).collect(Collectors.toSet());

        return characterAdventureRepository.findActiveParty(adventureIds)
                .stream()
                .collect(Collectors.groupingBy(AdventurePartyMember::adventureId));
    }

    @Override
    @Transactional
    public void updateCharacter(WikiViewer viewer, UpdateCharacterCommand command, @Nullable byte[] image) {
        var character = editableCharacter(
                viewer,
                command.id(),
                command.slug()
        );
        log.info(
                "Wiki user {} is updating character {}",
                viewer.account().id(),
                character.getId()
        );

        characterMapper.apply(command, character);
        if (viewer.account().isAdmin() && command.points() != null) {
            character.setPoints(command.points());
        }

        if (image != null) {
            var slug = StringUtils.defaultIfBlank(character.getSlug(), character.getId().toString());
            character.setImage(wikiImageService.save(
                    WikiImageType.PORTRAIT,
                    slug,
                    image
            ));
        }

        characterRepository.save(character);
    }

    @Override
    @Transactional
    public void updateNotes(WikiViewer viewer, UpdateCharacterNotesCommand command) {
        var character = editableCharacter(
                viewer,
                command.id(),
                command.slug()
        );
        if (StringUtils.isNotEmpty(command.characterNotes())) {
            character.setNotes(command.characterNotes());
            characterRepository.save(character);
        }
    }

    private Character editableCharacter(WikiViewer viewer, Integer id, @Nullable String slug) {
        var character = characterRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NoSuchElementException("Character not found"));
        viewer.requireOwner(character);
        var matches = StringUtils.isNotEmpty(slug)
                ? Strings.CS.equals(slug, character.getSlug())
                : viewer.character() != null && viewer.character().id().equals(id);
        if (!matches) {
            throw new AccessDeniedException("The selected character changed.");
        }

        return character;
    }

}
