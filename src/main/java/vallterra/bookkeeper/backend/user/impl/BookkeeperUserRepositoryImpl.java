package vallterra.bookkeeper.backend.user.impl;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.generated.tables.pojos.BookkeeperUser;
import org.springframework.stereotype.Repository;
import vallterra.bookkeeper.backend.repository.RepositoryRecords;
import vallterra.bookkeeper.backend.user.BookkeeperUserRepository;

import java.util.Optional;

import static org.jooq.generated.tables.BookkeeperUser.BOOKKEEPER_USER;

@Repository
@RequiredArgsConstructor
public class BookkeeperUserRepositoryImpl implements BookkeeperUserRepository {

    private final DSLContext db;

    @Override
    public BookkeeperUser getById(Integer bookkeeperUserId) {
        return db.selectFrom(BOOKKEEPER_USER)
                .where(BOOKKEEPER_USER.ID.eq(bookkeeperUserId))
                .fetchSingleInto(BookkeeperUser.class);
    }

    @Override
    public BookkeeperUser save(BookkeeperUser user) {
        var record = db.newRecord(BOOKKEEPER_USER, user);

        return RepositoryRecords.save(
                db,
                record,
                BOOKKEEPER_USER.ID,
                BookkeeperUser.class
        );
    }

    @Override
    public Optional<BookkeeperUser> findByUsernameIgnoreCase(String username) {
        return db.selectFrom(BOOKKEEPER_USER)
                .where(BOOKKEEPER_USER.USERNAME.equalIgnoreCase(username))
                .fetchOptionalInto(BookkeeperUser.class);
    }

}
