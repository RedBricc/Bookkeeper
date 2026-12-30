package vallterra.bookkeeper.test_record.record;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Table;
import org.jooq.TableField;
import org.jooq.UpdatableRecord;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import vallterra.bookkeeper.test_record.TestRecordInitializedException;
import vallterra.bookkeeper.test_record.TestRecordNotInitializedException;

import java.io.Serializable;
import java.util.function.UnaryOperator;

/**
 * Abstract class for testing CRUD operations on JOOQ records.
 *
 * @param <R> the JOOQ Record type
 * @param <P> the corresponding POJO type
 * @param <PK> the type of the primary key (ID) for the record
 * @param <S> the type of the implementing class, allowing for fluent method chaining
 */
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public abstract class JooqTestRecord<R extends UpdatableRecord<R>, P extends Serializable, PK extends Serializable, S extends JooqTestRecord<R, P, PK, S>> {

    private final DSLContext db;
    private PK internalId;

    @SuppressWarnings("unchecked") // Each fixture binds S to its own type for fluent updates.
    private S self() {
        return (S) this;
    }

    protected abstract Table<R> getTable();

    protected abstract TableField<R, PK> getIdField();

    protected abstract Class<P> getPojoClass();

    protected R getRecord() {
        return db.fetchSingle(getTable(), getIdField().eq(internalId));
    }

    public PK getId() throws TestRecordNotInitializedException {
        validateIsInitialized();

        return this.internalId;
    }

    @Transactional
    public S createMinimal() {
        validateIsNotInitialized();

        var record = db.newRecord(getTable());
        eraseNonIdFields(record);
        setMinimal(record).store();

        internalId = record.get(getIdField());

        return self();
    }

    @Transactional
    public void resetToMinimal() throws TestRecordNotInitializedException {
        validateIsInitialized();

        var record = eraseNonIdFields(getRecord());
        setMinimal(record).store();
    }

    @Transactional
    public S createFull() throws TestRecordInitializedException {
        validateIsNotInitialized();

        var record = db.newRecord(getTable());
        setFull(record).store();

        internalId = record.get(getIdField());

        return self();
    }

    @Transactional
    public void resetToFull() throws TestRecordNotInitializedException {
        validateIsInitialized();

        var record = eraseNonIdFields(getRecord());
        setFull(record).store();
    }

    public P fetch() throws TestRecordNotInitializedException {
        validateIsInitialized();

        return db.selectFrom(getTable())
                .where(getIdField().eq(internalId))
                .fetchSingleInto(getPojoClass());
    }

    @Transactional
    public S update(@NotNull UnaryOperator<P> update) throws TestRecordNotInitializedException {
        validateIsInitialized();

        var record = getRecord();

        record.from(update.apply(record.into(getPojoClass())));
        record.store();

        return self();
    }

    @Transactional
    public void delete() throws TestRecordNotInitializedException {
        validateIsInitialized();

        db.delete(getTable())
                .where(getIdField().eq(internalId))
                .execute();
    }

    @Transactional
    public P createMinimalAndFetch() throws TestRecordInitializedException {
        return createMinimal().fetch();
    }

    @Transactional
    public P createFullAndFetch() throws TestRecordInitializedException {
        return createFull().fetch();
    }

    @Transactional
    public void createMinimal(@NotNull UnaryOperator<P> override) {
        createMinimal().update(override);
    }

    @Transactional
    public void createFull(@NotNull UnaryOperator<P> override) {
        createFull().update(override);
    }

    @Transactional
    public P updateAndFetch(@NotNull UnaryOperator<P> update) throws TestRecordNotInitializedException {
        return update(update).fetch();
    }

    public boolean isActive() {
        return internalId != null && db.fetchExists(getTable(), getIdField().eq(internalId));
    }

    private void validateIsNotInitialized() throws TestRecordInitializedException {
        if (isActive()) {
            throw new TestRecordInitializedException("The record is already initialized and cannot be created again.");
        }
    }

    private void validateIsInitialized() throws TestRecordNotInitializedException {
        if (!isActive()) {
            throw new TestRecordNotInitializedException();
        }
    }

    protected abstract R setMinimal(R record);

    protected abstract R setFull(R record);

    private R eraseNonIdFields(R record) {
        for (var field : getTable().fields()) {
            if (field.equals(getIdField())) {
                continue;
            }

            record.set(field, null);
        }

        return record;
    }

}
