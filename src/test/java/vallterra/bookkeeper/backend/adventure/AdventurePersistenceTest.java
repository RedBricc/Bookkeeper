package vallterra.bookkeeper.backend.adventure;

import lombok.RequiredArgsConstructor;
import org.jooq.exception.NoDataFoundException;
import org.jooq.generated.tables.pojos.Adventure;
import org.jooq.generated.tables.pojos.CharacterAdventure;
import org.jooq.generated.tables.pojos.Quest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import vallterra.bookkeeper.backend.quest.QuestRepository;
import vallterra.bookkeeper.support.AbstractBookkeeperIntegrationTest;
import vallterra.bookkeeper.test_record.factory.JooqTestRecordService;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class AdventurePersistenceTest extends AbstractBookkeeperIntegrationTest {

    private final JooqTestRecordService jooqTestRecordService;
    private final QuestRepository questRepository;
    private final AdventureRepository adventureRepository;
    private final CharacterAdventureRepository characterAdventureRepository;

    @Test
    void includesAllCharactersForOnlyTheSelectedAdventure() {
        var selected = adventureRepository.save(new Adventure().setSlug(UUID.randomUUID().toString()));
        var other = adventureRepository.save(new Adventure().setSlug(UUID.randomUUID().toString()));
        var first = jooqTestRecordService.newTestCharacter().update(c -> c.setName("Arya"));
        var second = jooqTestRecordService.newTestCharacter().update(c -> c.setName("Bryn"));

        var active = characterAdventureRepository.save(new CharacterAdventure()
                .setCharacterId(first.getId())
                .setAdventureId(selected.getId())
                .setNotes("Scouting")
                .setInParty(true));
        var inactive = characterAdventureRepository.save(new CharacterAdventure()
                .setCharacterId(second.getId())
                .setAdventureId(selected.getId())
                .setNotes("Resting")
                .setInParty(false));
        characterAdventureRepository.save(new CharacterAdventure()
                .setCharacterId(first.getId())
                .setAdventureId(other.getId())
                .setNotes("Elsewhere")
                .setInParty(true));

        assertThat(characterAdventureRepository.findCharactersByAdventureId(selected.getId()))
                .containsExactlyInAnyOrder(
                        new AdventureCharacter(
                                active.getId(),
                                first.getId(),
                                "Scouting",
                                true,
                                "Arya"
                        ),
                        new AdventureCharacter(
                                inactive.getId(),
                                second.getId(),
                                "Resting",
                                false,
                                "Bryn"
                        )
                );
    }

    @Test
    void savesChangesToAnExistingQuestAndAdventure() {
        var quest = questRepository.save(new Quest()
                .setName("Test quest")
                .setLocation("Eldoor")
                .setPoints(10));
        var adventure = adventureRepository.save(new Adventure()
                .setSlug(UUID.randomUUID().toString())
                .setQuestId(quest.getId())
                .setNotes("Original notes"));

        questRepository.save(quest.setPoints(15));
        assertThat(adventure.getCreatedAt()).isNotNull();
        var updated = adventureRepository.save(adventure.setNotes("Revised notes"));

        assertThat(updated.getCreatedAt()).isEqualTo(adventure.getCreatedAt());
        assertThat(updated.getUpdatedAt()).isNotNull();

        assertThat(questRepository.findById(quest.getId()).orElseThrow().getPoints()).isEqualTo(15);
        assertThat(adventureRepository.findByQuestId(quest.getId()))
                .singleElement()
                .satisfies(saved -> {
                    assertThat(saved.getId()).isEqualTo(adventure.getId());
                    assertThat(saved.getNotes()).isEqualTo("Revised notes");
                });
    }

    @Test
    void updatesParticipationAndRefusesToRecreateDeletedRows() {
        var quest = questRepository.save(new Quest().setName("Quest").setLocation("Eldoor"));
        var adventure = adventureRepository.save(new Adventure()
                .setQuestId(quest.getId())
                .setSlug(UUID.randomUUID().toString()));
        var character = jooqTestRecordService.newTestCharacter();
        var participation = characterAdventureRepository.save(new CharacterAdventure()
                .setCharacterId(character.getId())
                .setAdventureId(adventure.getId())
                .setInParty(true));

        var updated = characterAdventureRepository.save(participation.setInParty(false));

        assertThat(updated.getId()).isEqualTo(participation.getId());
        assertThat(characterAdventureRepository.findById(updated.getId()).orElseThrow().getInParty()).isFalse();

        characterAdventureRepository.deleteById(updated.getId());
        assertThrows(NoDataFoundException.class, () -> characterAdventureRepository.save(updated));
        assertThat(characterAdventureRepository.findById(updated.getId())).isEmpty();

        adventureRepository.deleteById(adventure.getId());
        assertThrows(NoDataFoundException.class, () -> adventureRepository.save(adventure));
        assertThat(adventureRepository.findById(adventure.getId())).isEmpty();

        questRepository.deleteById(quest.getId());
        assertThrows(NoDataFoundException.class, () -> questRepository.save(quest));
        assertThat(questRepository.findById(quest.getId())).isEmpty();
    }

}
