package vallterra.bookkeeper.backend.adventure.impl;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.generated.tables.pojos.CharacterAdventure;
import org.springframework.stereotype.Repository;
import vallterra.bookkeeper.backend.adventure.AdventureCharacter;
import vallterra.bookkeeper.backend.adventure.AdventurePartyMember;
import vallterra.bookkeeper.backend.adventure.CharacterActivity;
import vallterra.bookkeeper.backend.adventure.CharacterAdventureRepository;
import vallterra.bookkeeper.backend.repository.RepositoryRecords;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.jooq.Records.mapping;
import static org.jooq.generated.Tables.ADVENTURE;
import static org.jooq.generated.Tables.CHARACTER;
import static org.jooq.generated.Tables.CHARACTER_ADVENTURE;
import static org.jooq.generated.Tables.QUEST;
import static org.jooq.impl.DSL.falseCondition;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.val;

@Repository
@RequiredArgsConstructor
public class CharacterAdventureRepositoryImpl implements CharacterAdventureRepository {

    private final DSLContext db;

    @Override
    public Optional<CharacterAdventure> findById(Integer id) {
        return db.selectFrom(CHARACTER_ADVENTURE)
                .where(CHARACTER_ADVENTURE.ID.eq(id))
                .fetchOptionalInto(CharacterAdventure.class);
    }

    @Override
    public Optional<CharacterAdventure> findByIdForUpdate(Integer id) {
        return db.selectFrom(CHARACTER_ADVENTURE)
                .where(CHARACTER_ADVENTURE.ID.eq(id))
                .forUpdate()
                .fetchOptionalInto(CharacterAdventure.class);
    }

    @Override
    public Optional<CharacterAdventure> findActive(Integer adventureId, Integer characterId) {
        return db.selectFrom(CHARACTER_ADVENTURE)
                .where(CHARACTER_ADVENTURE.ADVENTURE_ID.eq(adventureId))
                .and(CHARACTER_ADVENTURE.CHARACTER_ID.eq(characterId))
                .and(CHARACTER_ADVENTURE.IN_PARTY.isTrue())
                .fetchOptionalInto(CharacterAdventure.class);
    }

    @Override
    public List<CharacterActivity> findActivity(Integer characterId,
                                                boolean shouldIncludeInactive,
                                                boolean shouldIncludeNotes) {
        var condition = CHARACTER_ADVENTURE.CHARACTER_ID.eq(characterId);
        if (!shouldIncludeInactive) {
            condition = condition.and(CHARACTER_ADVENTURE.IN_PARTY.isTrue());
        }

        return db.select(
                CHARACTER_ADVENTURE.ID,
                ADVENTURE.ID,
                ADVENTURE.SLUG,
                QUEST.NAME,
                CHARACTER_ADVENTURE.IN_PARTY,
                shouldIncludeNotes ? CHARACTER_ADVENTURE.NOTES : val("")
        )
                .from(CHARACTER_ADVENTURE)
                .join(ADVENTURE).on(ADVENTURE.ID.eq(CHARACTER_ADVENTURE.ADVENTURE_ID))
                .join(QUEST).on(QUEST.ID.eq(ADVENTURE.QUEST_ID))
                .where(condition)
                .orderBy(ADVENTURE.CREATED_AT.desc(), ADVENTURE.ID.desc())
                .fetch(mapping(CharacterActivity::new));
    }

    @Override
    public List<AdventurePartyMember> findActiveParty(Set<Integer> adventureIds) {
        if (adventureIds.isEmpty()) {
            return List.of();
        }

        return db.select(
                CHARACTER_ADVENTURE.ADVENTURE_ID,
                CHARACTER.ID,
                CHARACTER.NAME,
                CHARACTER.SLUG
        )
                .from(CHARACTER_ADVENTURE)
                .join(CHARACTER).on(CHARACTER.ID.eq(CHARACTER_ADVENTURE.CHARACTER_ID))
                .where(CHARACTER_ADVENTURE.ADVENTURE_ID.in(adventureIds))
                .and(CHARACTER_ADVENTURE.IN_PARTY.isTrue())
                .orderBy(CHARACTER.NAME)
                .fetch(mapping(AdventurePartyMember::new));
    }

    @Override
    public void replaceParty(Integer adventureId, Set<Integer> characterIds) {
        // Change only membership status so a returning character keeps the same link and private notes.
        var selected = characterIds.isEmpty() ? falseCondition() : CHARACTER_ADVENTURE.CHARACTER_ID.in(characterIds);
        db.update(CHARACTER_ADVENTURE)
                .set(CHARACTER_ADVENTURE.IN_PARTY, selected)
                .where(CHARACTER_ADVENTURE.ADVENTURE_ID.eq(adventureId))
                .and(CHARACTER_ADVENTURE.IN_PARTY.ne(selected))
                .execute();

        if (characterIds.isEmpty()) {
            return;
        }

        var newMembers = db.select(
                CHARACTER.ID,
                val(adventureId),
                val(""),
                val(true)
        )
                .from(CHARACTER)
                .where(CHARACTER.ID.in(characterIds))
                .andNotExists(selectOne()
                        .from(CHARACTER_ADVENTURE)
                        .where(CHARACTER_ADVENTURE.ADVENTURE_ID.eq(adventureId))
                        .and(CHARACTER_ADVENTURE.CHARACTER_ID.eq(CHARACTER.ID)));

        db.insertInto(CHARACTER_ADVENTURE)
                .columns(
                        CHARACTER_ADVENTURE.CHARACTER_ID,
                        CHARACTER_ADVENTURE.ADVENTURE_ID,
                        CHARACTER_ADVENTURE.NOTES,
                        CHARACTER_ADVENTURE.IN_PARTY
                )
                .select(newMembers)
                .onConflict(CHARACTER_ADVENTURE.CHARACTER_ID, CHARACTER_ADVENTURE.ADVENTURE_ID)
                .doUpdate()
                .set(CHARACTER_ADVENTURE.IN_PARTY, true)
                .where(CHARACTER_ADVENTURE.IN_PARTY.isFalse())
                .execute();
    }

    @Override
    public CharacterAdventure save(CharacterAdventure characterAdventure) {
        var record = db.newRecord(CHARACTER_ADVENTURE, characterAdventure);

        return RepositoryRecords.save(
                db,
                record,
                CHARACTER_ADVENTURE.ID,
                CharacterAdventure.class
        );
    }

    @Override
    public void deleteById(Integer id) {
        db.deleteFrom(CHARACTER_ADVENTURE)
                .where(CHARACTER_ADVENTURE.ID.eq(id))
                .execute();
    }

    @Override
    public List<AdventureCharacter> findCharactersByAdventureId(Integer adventureId) {
        return db.select(
                CHARACTER_ADVENTURE.ID,
                CHARACTER_ADVENTURE.CHARACTER_ID,
                CHARACTER_ADVENTURE.NOTES,
                CHARACTER_ADVENTURE.IN_PARTY,
                CHARACTER.NAME
        )
                .from(CHARACTER_ADVENTURE)
                .join(CHARACTER).on(CHARACTER.ID.eq(CHARACTER_ADVENTURE.CHARACTER_ID))
                .where(CHARACTER_ADVENTURE.ADVENTURE_ID.eq(adventureId))
                .fetch(mapping(AdventureCharacter::new));
    }

}
