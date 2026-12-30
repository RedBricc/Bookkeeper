package vallterra.bookkeeper.backend.adventure.impl;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.generated.tables.pojos.CharacterAdventure;
import org.springframework.stereotype.Repository;
import vallterra.bookkeeper.backend.adventure.AdventureCharacter;
import vallterra.bookkeeper.backend.adventure.CharacterAdventureRepository;
import vallterra.bookkeeper.backend.repository.RepositoryRecords;

import java.util.List;
import java.util.Optional;

import static org.jooq.Records.mapping;
import static org.jooq.generated.Tables.CHARACTER;
import static org.jooq.generated.Tables.CHARACTER_ADVENTURE;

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
