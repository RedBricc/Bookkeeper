package vallterra.bookkeeper.ui.component.filter;

import com.vaadin.flow.component.Component;
import org.apache.commons.lang3.NumberRange;
import org.apache.commons.lang3.Range;
import org.jooq.impl.DSL;
import org.jooq.types.YearToSecond;
import org.junit.jupiter.api.Test;
import vallterra.bookkeeper.ui.component.filter.component.DurationFilter;
import vallterra.bookkeeper.ui.component.filter.component.ToggleableDateRangeFilter;
import vallterra.bookkeeper.ui.component.filter.component.ToggleableDurationRangeFilter;
import vallterra.bookkeeper.ui.component.filter.component.ToggleableNumberRangeFilter;

import java.time.LocalDate;
import java.util.Comparator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.jooq.generated.Tables.CHARACTER;
import static org.jooq.generated.Tables.POINT_REWARD;
import static org.jooq.generated.Tables.QUEST;

class RangeFilterTest {

    @Test
    void numberFilterUsesInclusiveBoundsAndRetainsTheRangeAcrossModeChanges() {
        var filter = new ToggleableNumberRangeFilter(CHARACTER.LEVEL);
        assertThat(filter.getCondition()).isNull();

        filter.setValue(new NumberRange<>(
                3,
                7,
                Comparator.comparingDouble(Number::doubleValue)
        ));
        assertThat(filter.getCondition()).isEqualTo(CHARACTER.LEVEL.between(3, 7));

        filter.toggle();
        assertThat(filter.getCondition()).isEqualTo(CHARACTER.LEVEL.eq(3));

        filter.toggle();
        assertThat(filter.getCondition()).isEqualTo(CHARACTER.LEVEL.between(3, 7));

        filter.clear();
        assertThat(filter.getCondition()).isNull();
    }

    @Test
    void durationFilterMatchesAnExactDurationAndClearsBothFields() {
        var filter = new ToggleableDurationRangeFilter(POINT_REWARD.DURATION);
        var duration = YearToSecond.valueOf("0-0 0 0:05:00.0");

        filter.setValue(Range.of(duration, duration));

        assertThat(filter.getCondition()).isEqualTo(POINT_REWARD.DURATION.eq(duration));

        filter.clear();
        assertThat(filter.getCondition()).isNull();
    }

    @Test
    void dateFilterPreservesTimestampBoundsAndMatchesTheCalendarDateInExactMode() {
        var filter = new ToggleableDateRangeFilter(QUEST.COMPLETED_AT);
        var start = LocalDate.of(
                2026,
                12,
                1
        );
        var end = start.plusDays(2);
        filter.setValue(Range.of(start, end));

        assertThat(filter.getCondition()).isEqualTo(QUEST.COMPLETED_AT.between(start.atStartOfDay(), end.atStartOfDay()));

        filter.toggle();
        assertThat(filter.getCondition()).isEqualTo(DSL.cast(QUEST.COMPLETED_AT, LocalDate.class).eq(start));

        filter.clear();
        assertThat(filter.getCondition()).isNull();
    }

    @Test
    void durationFilterHandlesSingleBoundsAndIgnoresAnEndBeforeTheStart() {
        var filter = new ToggleableDurationRangeFilter(POINT_REWARD.DURATION);
        var inputs = filter.getChildren()
                .flatMap(Component::getChildren)
                .filter(DurationFilter.class::isInstance)
                .map(DurationFilter.class::cast)
                .toList();
        var lower = inputs.getLast();
        var upper = inputs.getFirst();
        var five = YearToSecond.valueOf("0-0 0 0:05:00.0");
        var ten = YearToSecond.valueOf("0-0 0 0:10:00.0");

        lower.setValue(ten);
        assertThat(filter.getCondition()).isEqualTo(POINT_REWARD.DURATION.ge(ten));

        upper.setValue(five);
        assertThat(filter.getCondition()).isEqualTo(POINT_REWARD.DURATION.ge(ten));

        lower.clear();
        assertThat(filter.getCondition()).isEqualTo(POINT_REWARD.DURATION.le(five));

        upper.clear();
        assertThat(filter.getCondition()).isNull();
    }

    @Test
    void checksBothEndsOfAnAscendingDurationRange() {
        var filter = new ToggleableDurationRangeFilter(POINT_REWARD.DURATION);
        var lower = YearToSecond.valueOf("0-0 0 0:05:00.0");
        var upper = YearToSecond.valueOf("0-0 0 0:10:00.0");

        filter.setValue(Range.of(lower, upper));

        assertThat(filter.getCondition()).isEqualTo(POINT_REWARD.DURATION.between(lower, upper));
    }

}
