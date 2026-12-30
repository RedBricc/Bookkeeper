package vallterra.bookkeeper.ui.component.filter.component;

import jakarta.annotation.Nullable;
import org.apache.commons.lang3.Range;
import org.jooq.TableField;
import vallterra.bookkeeper.ui.component.filter.FilterLabelPosition;
import vallterra.bookkeeper.ui.component.filter.FilterMode;

import java.time.LocalDate;
import java.time.temporal.Temporal;
import java.util.Objects;

public class ToggleableDateRangeFilter extends ToggleableRangeFilter<LocalDate, Range<LocalDate>> {

    public ToggleableDateRangeFilter(TableField<?, ? extends Temporal> field) {
        this(
                field,
                FilterLabelPosition.TOP,
                FilterMode.RANGE
        );
    }

    public ToggleableDateRangeFilter(TableField<?, ? extends Temporal> field,
                                     FilterLabelPosition labelPosition,
                                     FilterMode mode) {
        super(
                field,
                labelPosition,
                mode,
                "date",
                () -> {
                    var input = new DateFilter(field, FilterLabelPosition.NONE);
                    input.setManualValidation(true);

                    return input;
                }
        );
    }

    @Override
    protected void showRange(Range<LocalDate> value) {
        setBounds(value.getMinimum(), value.getMaximum());
    }

    @Override
    protected Range<LocalDate> range(@Nullable LocalDate start, @Nullable LocalDate end) {
        return Range.of(
                Objects.requireNonNullElse(start, LocalDate.MIN),
                Objects.requireNonNullElse(end, LocalDate.MAX)
        );
    }

}
