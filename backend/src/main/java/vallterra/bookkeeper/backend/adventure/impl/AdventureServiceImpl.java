package vallterra.bookkeeper.backend.adventure.impl;

import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jooq.generated.tables.pojos.Adventure;
import org.jooq.generated.tables.pojos.Quest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vallterra.bookkeeper.backend.adventure.AdventureDetails;
import vallterra.bookkeeper.backend.adventure.AdventureMapper;
import vallterra.bookkeeper.backend.adventure.AdventureRepository;
import vallterra.bookkeeper.backend.adventure.AdventureService;
import vallterra.bookkeeper.backend.adventure.CharacterAdventureRepository;
import vallterra.bookkeeper.backend.adventure.UpdateAdventureCommand;
import vallterra.bookkeeper.backend.adventure.UpdateAdventureNotesCommand;
import vallterra.bookkeeper.backend.image.WikiImageService;
import vallterra.bookkeeper.backend.image.WikiImageType;
import vallterra.bookkeeper.backend.quest.QuestRepository;
import vallterra.bookkeeper.backend.user.CharacterRepository;
import vallterra.bookkeeper.backend.user.WikiCharacter;
import vallterra.bookkeeper.backend.user.WikiViewer;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdventureServiceImpl implements AdventureService {

    private final AdventureRepository adventureRepository;
    private final QuestRepository questRepository;
    private final CharacterAdventureRepository characterAdventureRepository;
    private final CharacterRepository characterRepository;
    private final AdventureMapper adventureMapper;
    private final WikiImageService wikiImageService;

    @Override
    @Transactional(readOnly = true)
    public AdventureDetails getAdventure(WikiViewer viewer, String slug, boolean isEditing) {
        if (isEditing) {
            viewer.requireAdmin();
        }

        var adventure = adventure(slug);
        var quest = quest(adventure);
        if (!viewer.account().isAdmin()) {
            quest.setDmNotes("");
        }

        var party = characterAdventureRepository.findActiveParty(Set.of(adventure.getId()));
        var membership = viewer.selectedCharacterId()
                .flatMap(characterId -> characterAdventureRepository.findActive(adventure.getId(), characterId))
                .orElse(null);
        var members = isEditing ? characterRepository.findGuildMembers() : List.<WikiCharacter>of();

        return new AdventureDetails(
                adventure,
                quest,
                party,
                membership,
                members
        );
    }

    @Override
    @Transactional
    public void updateAdventure(WikiViewer viewer, UpdateAdventureCommand command, @Nullable byte[] map) {
        viewer.requireAdmin();
        var adventure = adventure(command.slug());
        var quest = quest(adventure);
        log.info(
                "Wiki user {} is updating adventure {} and quest {}",
                viewer.account().id(),
                adventure.getId(),
                quest.getId()
        );

        adventureMapper.applyQuest(command, quest);
        quest.setCompletedAt(command.completedAt());
        questRepository.save(quest);

        if (StringUtils.isNotEmpty(command.adventureNotes())) {
            adventure.setNotes(command.adventureNotes());
        }

        if (map != null) {
            var filename = wikiImageService.save(
                    WikiImageType.ADVENTURE_MAP,
                    adventure.getSlug(),
                    map
            );
            adventure.setMap(WikiImageType.ADVENTURE_MAP.url(filename));
        }

        adventureRepository.save(adventure);

        var party = command.party() == null
                ? Set.<Integer>of()
                : command.party().stream().filter(Objects::nonNull).collect(Collectors.toSet());
        characterAdventureRepository.replaceParty(adventure.getId(), party);
    }

    @Override
    @Transactional
    public void updateNotes(WikiViewer viewer, UpdateAdventureNotesCommand command) {
        var membership = characterAdventureRepository.findByIdForUpdate(command.characterAdventureId())
                .orElseThrow(() -> new NoSuchElementException("Adventure membership not found"));
        if (!viewer.account().isAdmin()
                && (!Boolean.TRUE.equals(membership.getInParty())
                || viewer.selectedCharacterId().filter(membership.getCharacterId()::equals).isEmpty())) {
            throw new AccessDeniedException("You cannot edit these adventure notes.");
        }

        if (StringUtils.isNotEmpty(command.characterAdventureNotes())) {
            membership.setNotes(command.characterAdventureNotes());
            characterAdventureRepository.save(membership);
        }
    }

    private Adventure adventure(String slug) {
        return adventureRepository.findBySlug(slug)
                .orElseThrow(() -> new NoSuchElementException("Adventure not found"));
    }

    private Quest quest(Adventure adventure) {
        if (adventure.getQuestId() == null) {
            throw new NoSuchElementException("Adventure has no quest");
        }

        return questRepository.findById(adventure.getQuestId())
                .orElseThrow(() -> new NoSuchElementException("Quest not found"));
    }

}
