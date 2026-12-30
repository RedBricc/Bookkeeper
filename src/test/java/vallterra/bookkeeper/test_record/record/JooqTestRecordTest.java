package vallterra.bookkeeper.test_record.record;

import lombok.RequiredArgsConstructor;
import org.jooq.Record;
import org.jooq.Table;
import org.jooq.TableField;
import org.jooq.generated.tables.pojos.Character;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import vallterra.bookkeeper.support.AbstractBookkeeperIntegrationTest;
import vallterra.bookkeeper.test_record.TestRecordInitializedException;
import vallterra.bookkeeper.test_record.TestRecordNotInitializedException;

import java.util.stream.Stream;

import static org.jooq.generated.tables.Character.CHARACTER;
import static org.junit.jupiter.api.Assertions.*;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class JooqTestRecordTest extends AbstractBookkeeperIntegrationTest {

    private final ObjectProvider<TestCharacter> testCharacterProvider;
    private final ObjectProvider<JooqTestRecord<?, ?, ?, ?>> fixtures;
    private TestCharacter testCharacter;

    @BeforeEach
    void setUp() {
        testCharacter = testCharacterProvider.getObject();
    }

    @Test
    void shouldCreateMinimal() {
        testCharacter.createMinimal();
        var id = testCharacter.getId();
        assertNotNull(id, "ID should not be null after createMinimal");

        var record = testCharacter.getRecord();

        assertNotNull(record, "Fetched record should not be null");
        assertOnlyMinimalFieldsSet(
                CHARACTER,
                CHARACTER.ID,
                record
        );
    }

    @Test
    void shouldCreateMinimalAndFetch() {
        var pojo = testCharacter.createMinimalAndFetch();
        var id = testCharacter.getId();
        assertNotNull(id, "ID should not be null after createMinimal");

        var record = testCharacter.getRecord();

        assertNotNull(record, "Fetched record should not be null");
        assertOnlyMinimalFieldsSet(
                CHARACTER,
                CHARACTER.ID,
                record
        );

        assertEquals(
                record.into(Character.class),
                pojo,
                "Fetched POJO should match the record"
        );
    }

    @Test
    void shouldResetToMinimal() {
        var fullPojo = testCharacter.createFullAndFetch();
        testCharacter.resetToMinimal();

        var pojo = testCharacter.fetch();
        assertNotEquals(
                fullPojo,
                pojo,
                "Reset minimal POJO should not match initial full POJO"
        );

        var record = testCharacter.getRecord();

        assertNotNull(record, "Record should not be null after resetToMinimal");
        assertOnlyMinimalFieldsSet(
                CHARACTER,
                CHARACTER.ID,
                record
        );

        assertEquals(
                record.into(Character.class),
                pojo,
                "Fetched POJO should match the record"
        );
    }

    @Test
    void shouldCreateFull() {
        testCharacter.createFull();
        var id = testCharacter.getId();
        assertNotNull(id, "ID should not be null after createFull");

        var record = testCharacter.getRecord();

        assertNotNull(record, "Fetched record should not be null");
        assertAllFieldsSet(CHARACTER, record);
    }

    @Test
    void shouldCreateFullAndFetch() {
        var pojo = testCharacter.createFullAndFetch();
        assertNotNull(pojo.getId(), "ID should not be null after createFullAndFetch");

        var record = testCharacter.getRecord();

        assertAllFieldsSet(CHARACTER, record);
        assertEquals(
                record.into(Character.class),
                pojo,
                "Fetched POJO should match the record"
        );
    }

    @Test
    void shouldResetToFull() {
        var minimalPojo = testCharacter.createMinimalAndFetch();
        testCharacter.resetToFull();

        var pojo = testCharacter.fetch();
        assertNotEquals(
                minimalPojo,
                pojo,
                "Reset full POJO should not match initial minimal POJO"
        );

        var record = testCharacter.getRecord();

        assertNotNull(record, "Record should not be null after resetToMinimal");
        assertAllFieldsSet(CHARACTER, record);

        assertEquals(
                record.into(Character.class),
                pojo,
                "Fetched POJO should match the record"
        );
    }

    @Test
    void shouldUpdate() {
        testCharacter.createMinimal();
        var updated = testCharacter.update(pojo ->
                pojo.setName("Updated Name")
        );

        assertEquals(
                "Updated Name",
                updated.fetch().getName(),
                "Name should be updated"
        );
    }

    @Test
    void shouldUpdateAndFetch() {
        testCharacter.createMinimal();
        var updated = testCharacter.updateAndFetch(pojo ->
                pojo.setName("Updated Name")
        );

        assertEquals(
                "Updated Name",
                updated.getName(),
                "Name should be updated"
        );
    }

    @Test
    void shouldCreateMinimalWithOverrides() {
        testCharacter.createMinimal(pojo -> pojo.setName("Custom Name"));
        var id = testCharacter.getId();
        assertNotNull(id, "ID should not be null after createMinimal with overrides");

        var record = testCharacter.getRecord();

        assertNotNull(record, "Fetched record should not be null");
        assertOnlyMinimalFieldsSet(
                CHARACTER,
                CHARACTER.ID,
                record
        );
        assertEquals(
                "Custom Name",
                record.getName(),
                "Name should match the override"
        );
    }

    @Test
    void shouldCreateFullWithOverrides() {
        testCharacter.createFull(pojo -> pojo.setName("Custom Full Name"));
        var id = testCharacter.getId();
        assertNotNull(id, "ID should not be null after createFull with overrides");

        var record = testCharacter.getRecord();

        assertNotNull(record, "Fetched record should not be null");
        assertAllFieldsSet(CHARACTER, record);
        assertEquals(
                "Custom Full Name",
                record.getName(),
                "Name should match the override"
        );
    }

    @Test
    void shouldDeleteAndBeInactive() {
        testCharacter.createMinimal();
        testCharacter.delete();

        assertFalse(testCharacter.isActive(), "Record should not be active after delete");
        assertThrows(
                TestRecordNotInitializedException.class,
                testCharacter::getId,
                "getId() should throw if record is not initialized"
        );
    }

    @Test
    void shouldThrowWhenDoubleCreateMinimal() {
        testCharacter.createMinimal();

        assertThrows(
                TestRecordInitializedException.class,
                () -> testCharacter.createMinimal(),
                "Creating twice should throw TestRecordInitializedException"
        );
    }

    @Test
    void shouldThrowWhenDoubleCreateFull() {
        testCharacter.createFull();

        assertThrows(
                TestRecordInitializedException.class,
                () -> testCharacter.createFull(),
                "Creating twice should throw TestRecordInitializedException"
        );
    }

    @Test
    void shouldThrowWhenNotInitialized() {
        assertThrows(
                TestRecordNotInitializedException.class,
                () -> testCharacter.getId(),
                "getId() should throw when not initialized"
        );
        assertThrows(
                TestRecordNotInitializedException.class,
                () -> testCharacter.fetch(),
                "fetch() should throw when not initialized"
        );
        assertThrows(
                TestRecordNotInitializedException.class,
                () -> testCharacter.update(p -> p),
                "update() should throw when not initialized"
        );
        assertThrows(
                TestRecordNotInitializedException.class,
                () -> testCharacter.resetToMinimal(),
                "resetToMinimal() should throw when not initialized"
        );
        assertThrows(
                TestRecordNotInitializedException.class,
                () -> testCharacter.resetToFull(),
                "resetToFull() should throw when not initialized"
        );
    }

    Stream<JooqTestRecord<?, ?, ?, ?>> recordTypes() {
        return fixtures.stream();
    }

    @ParameterizedTest
    @MethodSource("recordTypes")
    void shouldSetAllRequiredFieldsInMinimal(JooqTestRecord<?, ?, ?, ?> fixture) {
        fixture.createMinimal();

        assertOnlyMinimalFieldsSet(
                fixture.getTable(),
                fixture.getIdField(),
                fixture.getRecord()
        );
    }

    @ParameterizedTest
    @MethodSource("recordTypes")
    void shouldSetAllFieldsInFull(JooqTestRecord<?, ?, ?, ?> fixture) {
        fixture.createFull();

        assertAllFieldsSet(fixture.getTable(), fixture.getRecord());
    }

    private void assertOnlyMinimalFieldsSet(Table<?> table, TableField<?, ?> idField, Record updated) {
        for (var f : table.fields()) {
            if (f.equals(idField)) {
                continue;
            }

            if (!f.getDataType().nullable()) {
                assertNotNull(updated.get(f),
                        "Field '" + f.getName() + "' should be non-null in minimal");
            } else {
                assertNull(updated.get(f),
                        "Field '" + f.getName() + "' should be null in minimal");
            }
        }
    }

    private void assertAllFieldsSet(Table<?> table, Record updated) {
        for (var f : table.fields()) {
            assertNotNull(updated.get(f),
                    "Field '" + f.getName() + "' should not be null in full");
        }
    }

}
