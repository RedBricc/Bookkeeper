package vallterra.bookkeeper.ui.view;

import com.vaadin.flow.data.provider.Query;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.Range;
import org.jooq.DSLContext;
import org.jooq.generated.tables.records.PointRewardRecord;
import org.jooq.types.YearToSecond;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import vallterra.bookkeeper.support.AbstractBookkeeperIntegrationTest;
import vallterra.bookkeeper.ui.component.filter.component.ToggleableDurationRangeFilter;
import vallterra.bookkeeper.ui.data.GridContext;
import vallterra.bookkeeper.ui.view.points.PointRewardsView;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.jooq.generated.Tables.POINT_REWARD;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class PointRewardsViewTest extends AbstractBookkeeperIntegrationTest {

    private final DSLContext db;
    private final GridContext gridContext;

    @Test
    void durationRangeIncludesBothEndpointsAndExcludesRewardsOutsideTheRange() {
        var reward = UUID.randomUUID().toString();
        for (var minutes : List.of(
                4,
                5,
                8,
                10,
                11
        )) {
            var record = db.newRecord(POINT_REWARD);
            record.setReward(reward);
            record.setPointCost(minutes);
            record.setDuration(duration(minutes));
            record.store();
        }

        var grid = new PointRewardsView(gridContext).grid();
        grid.addFixedCondition(POINT_REWARD.REWARD.eq(reward));
        var filter = new ToggleableDurationRangeFilter(POINT_REWARD.DURATION);
        filter.setValue(Range.of(duration(5), duration(10)));
        grid.registerFilter(filter);

        assertThat(grid.getDataProvider().fetch(new Query<>()))
                .extracting(PointRewardRecord::getPointCost)
                .containsExactlyInAnyOrder(
                        5,
                        8,
                        10
                );
    }

    private YearToSecond duration(int minutes) {
        return YearToSecond.valueOf("0-0 0 0:%02d:00.0".formatted(minutes));
    }

}
