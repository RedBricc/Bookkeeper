package vallterra.bookkeeper.backend.user.impl;

import lombok.RequiredArgsConstructor;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.generated.tables.pojos.WikiUser;
import org.springframework.stereotype.Repository;
import vallterra.bookkeeper.backend.repository.RepositoryRecords;
import vallterra.bookkeeper.backend.user.WikiAccount;
import vallterra.bookkeeper.backend.user.WikiUserRepository;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;

import static org.jooq.Records.mapping;
import static org.jooq.generated.Tables.V_WIKI_USER;
import static org.jooq.generated.Tables.WIKI_USER;

@Repository
@RequiredArgsConstructor
public class WikiUserRepositoryImpl implements WikiUserRepository {

    private final DSLContext db;

    @Override
    public Optional<WikiUser> findByUsername(String username) {
        return db.selectFrom(WIKI_USER)
                .where(WIKI_USER.USERNAME.eq(username))
                .fetchOptionalInto(WikiUser.class);
    }

    @Override
    public Optional<WikiAccount> findAccountById(Integer wikiUserId) {
        return findAccount(V_WIKI_USER.ID.eq(wikiUserId));
    }

    @Override
    public Optional<WikiAccount> findGuest() {
        return findAccount(V_WIKI_USER.USERNAME.eq(WikiAccount.GUEST));
    }

    private Optional<WikiAccount> findAccount(Condition condition) {
        return db.select(
                V_WIKI_USER.ID,
                V_WIKI_USER.VALLTERRA_USER_ID,
                V_WIKI_USER.USERNAME,
                V_WIKI_USER.ROLES.convertFrom(roles -> Set.copyOf(Arrays.asList(roles))),
                V_WIKI_USER.PREFERS_DARK,
                V_WIKI_USER.PREFERS_LARGE,
                V_WIKI_USER.ALLOW_LARGE
        )
                .from(V_WIKI_USER)
                .where(condition)
                .fetchOptional(mapping(WikiAccount::new));
    }

    @Override
    public WikiUser getById(Integer wikiUserId) {
        return db.selectFrom(WIKI_USER)
                .where(WIKI_USER.ID.eq(wikiUserId))
                .fetchSingleInto(WikiUser.class);
    }

    @Override
    public WikiUser save(WikiUser user) {
        var record = db.newRecord(WIKI_USER, user);

        return RepositoryRecords.save(
                db,
                record,
                WIKI_USER.ID,
                WikiUser.class
        );
    }

}
