package vallterra.bookkeeper.ui.component.filter.component;

import jakarta.annotation.Nullable;
import org.apache.commons.lang3.Range;
import org.jooq.TableField;
import org.jooq.types.YearToSecond;
import vallterra.bookkeeper.ui.component.filter.FilterLabelPosition;
import vallterra.bookkeeper.ui.component.filter.FilterMode;

import java.util.Objects;

public class ToggleableDurationRangeFilter extends ToggleableRangeFilter<YearToSecond, Range<YearToSecond>> {

    private static final YearToSecond MIN = YearToSecond.valueOf("-9999-12 -31 23:59:59.999999999");
    private static final YearToSecond MAX = YearToSecond.valueOf("9999-12 -31 23:59:59.999999999");

    public ToggleableDurationRangeFilter(TableField<?, YearToSecond> field) {
        this(
                field,
                FilterLabelPosition.TOP,
                FilterMode.RANGE
        );
    }

    public ToggleableDurationRangeFilter(TableField<?, YearToSecond> field,
                                         FilterLabelPosition labelPosition,
                                         FilterMode mode) {
        super(
                field,
                labelPosition,
                mode,
                "duration",
                () -> new DurationFilter(field, FilterLabelPosition.NONE)
        );
    }

    @Override
    protected void showRange(Range<YearToSecond> value) {
        setBounds(value.getMinimum(), value.getMaximum());
    }

    @Override
    protected Range<YearToSecond> range(@Nullable YearToSecond start, @Nullable YearToSecond end) {
        return Range.of(
                Objects.requireNonNullElse(start, MIN),
                Objects.requireNonNullElse(end, MAX)
        );
    }

}
