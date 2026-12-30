package vallterra.bookkeeper.backend.provider;

import com.vaadin.flow.data.provider.Query;
import com.vaadin.flow.data.provider.QuerySortOrder;
import com.vaadin.flow.data.provider.SortDirection;
import lombok.RequiredArgsConstructor;
import org.jooq.generated.tables.records.CharacterRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.BadSqlGrammarException;
import vallterra.bookkeeper.support.AbstractBookkeeperIntegrationTest;
import vallterra.bookkeeper.test_record.factory.JooqTestRecordService;
import vallterra.bookkeeper.ui.data.GridContext;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.jooq.generated.tables.Character.CHARACTER;
import static org.jooq.generated.tables.WikiUser.WIKI_USER;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class JooqDataProviderTest extends AbstractBookkeeperIntegrationTest {

    private final JooqTestRecordService jooqTestRecordService;
    private final GridContext gridContext;
    private JooqDataProvider<CharacterRecord, Void> dataProvider;
    private int refreshCount;

    @BeforeEach
    void setUp() {
        dataProvider = gridContext.createDataProvider(CHARACTER);
        refreshCount = 0;
        dataProvider.addDataProviderListener(_ -> refreshCount++);
    }

    @Test
    void startsWithoutFilters() {
        assertThat(dataProvider.getTable()).isEqualTo(CHARACTER);
        assertThat(dataProvider.hasConditions()).isFalse();
    }

    @Test
    void registersWithoutRefreshing() {
        var character = jooqTestRecordService.newTestCharacter();
        var id = dataProvider.registerCondition(CHARACTER.ID.eq(character.getId()));

        assertThat(id).isNotNull();
        assertThat(dataProvider.hasConditions()).isTrue();
        assertThat(ids()).containsExactly(character.getId());
        assertThat(refreshCount).isZero();
    }

    @Test
    void reservesAnEmptyFilterWithoutRestrictingRows() {
        var id = dataProvider.registerCondition(null);

        assertThat(id).isNotNull();
        assertThat(dataProvider.hasConditions()).isFalse();
        assertThat(refreshCount).isZero();
    }

    @Test
    void replacesThePreviousConditionAndRefreshesOnce() {
        var first = jooqTestRecordService.newTestCharacter().update(c -> c.setLevel(4).setInitiative(3));
        var second = jooqTestRecordService.newTestCharacter().update(c -> c.setLevel(5).setInitiative(5));
        dataProvider.addFixedCondition(CHARACTER.ID.in(first.getId(), second.getId()));
        var id = dataProvider.registerCondition(CHARACTER.LEVEL.eq(4));

        assertThat(ids()).containsExactly(first.getId());

        dataProvider.applyCondition(id, CHARACTER.INITIATIVE.ge(5));

        assertThat(dataProvider.hasConditions()).isTrue();
        assertThat(ids()).containsExactly(second.getId());
        assertThat(refreshCount).isOne();
    }

    @Test
    void removesOneFilterAndRefreshes() {
        var first = jooqTestRecordService.newTestCharacter();
        var second = jooqTestRecordService.newTestCharacter();
        var id = dataProvider.registerCondition(CHARACTER.ID.eq(first.getId()));

        assertThat(ids()).containsExactly(first.getId());

        dataProvider.removeCondition(id);

        assertThat(dataProvider.hasConditions()).isFalse();
        assertThat(ids()).contains(first.getId(), second.getId());
        assertThat(refreshCount).isOne();
    }

    @Test
    void clearsConditionsWithOptionalRefresh() {
        var character = jooqTestRecordService.newTestCharacter();
        dataProvider.registerCondition(CHARACTER.ID.ne(character.getId()));
        assertThat(ids()).doesNotContain(character.getId());

        dataProvider.clearConditions(false);

        assertThat(dataProvider.hasConditions()).isFalse();
        assertThat(ids()).contains(character.getId());
        assertThat(refreshCount).isZero();

        dataProvider.clearConditions();
        assertThat(refreshCount).isOne();
    }

    @Test
    void clearingRegularFiltersKeepsFixedConditions() {
        var character = jooqTestRecordService.newTestCharacter();
        dataProvider.addFixedCondition(CHARACTER.ID.ne(character.getId()));
        assertThat(dataProvider.hasConditions()).isFalse();

        dataProvider.clearConditions();

        assertThat(ids()).doesNotContain(character.getId());
        assertThat(refreshCount).isOne();

        dataProvider.clearFixedConditions(false);

        assertThat(ids()).contains(character.getId());
        assertThat(refreshCount).isOne();

        dataProvider.clearFixedConditions(true);
        assertThat(refreshCount).isEqualTo(2);
    }

    @Test
    void combinesFiltersAndCountsTheSameRowsBeforePagination() {
        var low = jooqTestRecordService.newTestCharacter().update(c -> c.setLevel(1));
        var middle = jooqTestRecordService.newTestCharacter().update(c -> c.setLevel(4));
        var high = jooqTestRecordService.newTestCharacter().update(c -> c.setLevel(10));
        dataProvider.addFixedCondition(CHARACTER.ID.in(List.of(
                low.getId(),
                middle.getId(),
                high.getId()
        )));
        dataProvider.addFixedCondition(CHARACTER.LEVEL.le(7));
        dataProvider.registerCondition(CHARACTER.LEVEL.ge(3));
        dataProvider.registerCondition(CHARACTER.LEVEL.lt(10));

        assertThat(ids()).containsExactly(middle.getId());
        assertThat(dataProvider.size(new Query<>())).isOne();

        dataProvider.clearConditions();
        var page = new Query<CharacterRecord, Void>(
                1,
                1,
                List.of(new QuerySortOrder(CHARACTER.LEVEL.getName(), SortDirection.DESCENDING)),
                null,
                null
        );

        assertThat(dataProvider.size(page)).isEqualTo(2);
        assertThat(dataProvider.fetch(page)).extracting(CharacterRecord::getId).containsExactly(low.getId());
        assertThat(ids()).containsExactlyInAnyOrder(low.getId(), middle.getId());
    }

    @Test
    void offersDistinctChoicesIndependentOfActiveFilters() {
        var name = UUID.randomUUID().toString();
        jooqTestRecordService.newTestCharacter().update(c -> c.setName(name));
        jooqTestRecordService.newTestCharacter().update(c -> c.setName(name));
        dataProvider.registerCondition(CHARACTER.NAME.ne(name));

        assertThat(dataProvider.findDistinctValues(CHARACTER.NAME)).containsOnlyOnce(name);
    }

    @Test
    void rejectsConditionsForAnUnrelatedTable() {
        dataProvider.registerCondition(WIKI_USER.ID.isNotNull());

        assertThrows(BadSqlGrammarException.class, this::ids);
    }

    private List<Integer> ids() {
        return dataProvider.fetch(new Query<>())
                .map(CharacterRecord::getId)
                .toList();
    }

}
