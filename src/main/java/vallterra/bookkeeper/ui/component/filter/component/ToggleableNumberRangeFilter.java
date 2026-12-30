package vallterra.bookkeeper.ui.component.filter.component;

import jakarta.annotation.Nullable;
import org.apache.commons.lang3.NumberRange;
import org.jooq.TableField;
import vallterra.bookkeeper.ui.component.filter.FilterLabelPosition;
import vallterra.bookkeeper.ui.component.filter.FilterMode;

import java.util.Comparator;
import java.util.Objects;

public class ToggleableNumberRangeFilter extends ToggleableRangeFilter<Double, NumberRange<Number>> {

    public ToggleableNumberRangeFilter(TableField<?, ? extends Number> field) {
        this(
                field,
                FilterLabelPosition.TOP,
                FilterMode.RANGE
        );
    }

    public ToggleableNumberRangeFilter(TableField<?, ? extends Number> field,
                                       FilterLabelPosition labelPosition,
                                       FilterMode mode) {
        super(
                field,
                labelPosition,
                mode,
                "number",
                () -> {
                    var input = new NumberFilter(field, FilterLabelPosition.NONE);
                    input.setManualValidation(true);

                    return input;
                }
        );
    }

    @Override
    protected void showRange(NumberRange<Number> value) {
        setBounds(value.getMinimum().doubleValue(), value.getMaximum().doubleValue());
    }

    @Override
    protected NumberRange<Number> range(@Nullable Double start, @Nullable Double end) {
        return new NumberRange<>(
                Objects.requireNonNullElse(start, Double.MIN_VALUE),
                Objects.requireNonNullElse(end, Double.MAX_VALUE),
                Comparator.comparingDouble(Number::doubleValue)
        );
    }

}
