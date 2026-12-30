package vallterra.bookkeeper.backend.repository;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.TableField;
import org.jooq.UpdatableRecord;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RepositoryRecords {

    // A detached POJO produces a new record even on edit. An update must never reinsert a deleted row.
    public static <R extends UpdatableRecord<R>, P> P save(DSLContext db,
                                                           R record,
                                                           TableField<R, Integer> idField,
                                                           Class<P> pojoType) {
        var id = record.get(idField);
        record.touched(idField, false);

        if (id == null) {
            return db.insertInto(record.getTable())
                    .set(record)
                    .returning()
                    .fetchSingleInto(pojoType);
        }

        return db.update(record.getTable())
                .set(record)
                .where(idField.eq(id))
                .returning()
                .fetchSingleInto(pojoType);
    }

}
