package vallterra.bookkeeper.backend.user.impl;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.generated.tables.pojos.Character;
import org.springframework.stereotype.Repository;
import vallterra.bookkeeper.backend.repository.RepositoryRecords;
import vallterra.bookkeeper.backend.user.CharacterRepository;

import java.util.Optional;

import static org.jooq.generated.Tables.CHARACTER;

@Repository
@RequiredArgsConstructor
public class CharacterRepositoryImpl implements CharacterRepository {

    private final DSLContext db;

    @Override
    public Optional<Character> findById(Integer id) {
        return db.selectFrom(CHARACTER)
                .where(CHARACTER.ID.eq(id))
                .fetchOptionalInto(Character.class);
    }

    @Override
    public Character getById(Integer id) {
        return db.selectFrom(CHARACTER)
                .where(CHARACTER.ID.eq(id))
                .fetchSingleInto(Character.class);
    }

    @Override
    public Character save(Character character) {
        var record = db.newRecord(CHARACTER, character);

        return RepositoryRecords.save(
                db,
                record,
                CHARACTER.ID,
                Character.class
        );
    }

}
