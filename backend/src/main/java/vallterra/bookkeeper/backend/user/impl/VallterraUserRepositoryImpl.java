package vallterra.bookkeeper.backend.user.impl;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.generated.tables.pojos.VallterraUser;
import org.springframework.stereotype.Repository;
import vallterra.bookkeeper.backend.repository.RepositoryRecords;
import vallterra.bookkeeper.backend.user.VallterraUserRepository;

import static org.jooq.generated.Tables.VALLTERRA_USER;

@Repository
@RequiredArgsConstructor
public class VallterraUserRepositoryImpl implements VallterraUserRepository {

    private final DSLContext db;

    @Override
    public VallterraUser save(VallterraUser user) {
        var record = db.newRecord(VALLTERRA_USER, user);

        return RepositoryRecords.save(
                db,
                record,
                VALLTERRA_USER.ID,
                VallterraUser.class
        );
    }

    @Override
    public VallterraUser getById(Integer vallterraUserId) {
        return db.selectFrom(VALLTERRA_USER)
                .where(VALLTERRA_USER.ID.eq(vallterraUserId))
                .fetchSingleInto(VallterraUser.class);
    }

}
