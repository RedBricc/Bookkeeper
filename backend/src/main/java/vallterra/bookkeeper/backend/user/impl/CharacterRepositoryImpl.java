package vallterra.bookkeeper.backend.user.impl;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Record1;
import org.jooq.SelectField;
import org.jooq.generated.tables.pojos.Character;
import org.springframework.stereotype.Repository;
import vallterra.bookkeeper.backend.repository.RepositoryRecords;
import vallterra.bookkeeper.backend.user.CharacterRepository;
import vallterra.bookkeeper.backend.user.WikiAccount;
import vallterra.bookkeeper.backend.user.WikiCharacter;

import java.util.List;
import java.util.Optional;

import static org.jooq.generated.Tables.CHARACTER;
import static org.jooq.generated.Tables.WIKI_USER;
import static org.jooq.impl.DSL.row;

@Repository
@RequiredArgsConstructor
public class CharacterRepositoryImpl implements CharacterRepository {

    private static final SelectField<WikiCharacter> WIKI_CHARACTER = row(
            CHARACTER.ID,
            CHARACTER.NAME,
            CHARACTER.SHORT_NAME,
            CHARACTER.SLUG,
            CHARACTER.IMAGE
    ).mapping(WikiCharacter::new);

    private final DSLContext db;

    @Override
    public Optional<Character> findById(Integer id) {
        return db.selectFrom(CHARACTER)
                .where(CHARACTER.ID.eq(id))
                .fetchOptionalInto(Character.class);
    }

    @Override
    public Optional<Character> findByIdForUpdate(Integer id) {
        return db.selectFrom(CHARACTER)
                .where(CHARACTER.ID.eq(id))
                .forUpdate()
                .fetchOptionalInto(Character.class);
    }

    @Override
    public Optional<Character> findBySlug(String slug) {
        return db.selectFrom(CHARACTER)
                .where(CHARACTER.SLUG.eq(slug))
                .fetchOptionalInto(Character.class);
    }

    @Override
    public List<WikiCharacter> findByWikiUserId(Integer wikiUserId) {
        return db.select(WIKI_CHARACTER)
                .from(CHARACTER)
                .where(CHARACTER.WIKI_USER_ID.eq(wikiUserId))
                .orderBy(CHARACTER.ID)
                .fetch(Record1::value1);
    }

    @Override
    public Optional<WikiCharacter> findLatestGuest() {
        return db.select(WIKI_CHARACTER)
                .from(CHARACTER)
                .join(WIKI_USER).on(WIKI_USER.ID.eq(CHARACTER.WIKI_USER_ID))
                .where(WIKI_USER.USERNAME.eq(WikiAccount.GUEST))
                .orderBy(CHARACTER.ID.desc())
                .limit(1)
                .fetchOptional(Record1::value1);
    }

    @Override
    public List<WikiCharacter> findGuildMembers() {
        return db.select(WIKI_CHARACTER)
                .from(CHARACTER)
                .where(CHARACTER.WIKI_USER_ID.isNotNull())
                .and(CHARACTER.NAME.ne("Traveler"))
                .orderBy(CHARACTER.ID)
                .fetch(Record1::value1);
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
