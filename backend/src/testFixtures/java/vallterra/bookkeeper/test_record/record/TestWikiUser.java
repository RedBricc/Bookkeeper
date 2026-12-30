package vallterra.bookkeeper.test_record.record;

import org.jooq.DSLContext;
import org.jooq.Table;
import org.jooq.TableField;
import org.jooq.generated.tables.pojos.WikiUser;
import org.jooq.generated.tables.records.WikiUserRecord;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import vallterra.bookkeeper.test_record.factory.JooqTestRecordService;

import static org.jooq.generated.tables.WikiUser.WIKI_USER;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class TestWikiUser extends JooqTestRecord<WikiUserRecord, WikiUser, Integer, TestWikiUser> {

    private final JooqTestRecordService jooqTestRecordService;

    public TestWikiUser(DSLContext db, JooqTestRecordService jooqTestRecordService) {
        super(db);
        this.jooqTestRecordService = jooqTestRecordService;
    }

    @Override
    protected Table<WikiUserRecord> getTable() {
        return WIKI_USER;
    }

    @Override
    protected TableField<WikiUserRecord, Integer> getIdField() {
        return WIKI_USER.ID;
    }

    @Override
    protected Class<WikiUser> getPojoClass() {
        return WikiUser.class;
    }

    @Override
    protected WikiUserRecord setMinimal(WikiUserRecord record) {
        var vallterraUser = jooqTestRecordService.newTestVallterraUser();

        return record
                .setVallterraUserId(vallterraUser.getId())
                .setUsername("Test User %s".formatted(vallterraUser.getId()))
                .setPassword("TestPassword123");
    }

    @Override
    protected WikiUserRecord setFull(WikiUserRecord record) {
        return setMinimal(record)
                .setPType("p");
    }

}
