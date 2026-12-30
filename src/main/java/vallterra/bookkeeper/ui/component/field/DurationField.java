package vallterra.bookkeeper.ui.component.field;

import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.shared.HasClearButton;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.data.value.HasValueChangeMode;
import com.vaadin.flow.data.value.ValueChangeMode;
import jakarta.annotation.Nullable;
import lombok.Getter;
import org.jooq.types.DayToSecond;
import org.jooq.types.YearToMonth;
import org.jooq.types.YearToSecond;

import java.io.Serial;
import java.util.List;

public class DurationField extends CustomField<YearToSecond>
        implements HasClearButton, HasValueChangeMode {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final YearToSecond EMPTY = YearToSecond.valueOf("0-0 0 0:0:0.0");

    @Getter
    private ValueChangeMode valueChangeMode;

    private final NumberField years;
    private final NumberField months;
    private final NumberField days;
    private final NumberField hours;
    private final NumberField minutes;
    private final NumberField seconds;
    private final List<NumberField> fields;

    public DurationField() {
        this(null);
    }

    public DurationField(@Nullable YearToSecond initialValue) {
        setManualValidation(true);

        years = createPartField(
                "Y",
                null,
                null
        );
        months = createPartField(
                "M",
                11d,
                years
        );
        days = createPartField(
                "D",
                29d,
                months
        );
        hours = createPartField(
                "h",
                23d,
                days
        );
        minutes = createPartField(
                "m",
                59d,
                hours
        );
        seconds = createPartField(
                "s",
                59d,
                minutes
        );

        fields = List.of(
                years,
                months,
                days,
                hours,
                minutes,
                seconds
        );
        setValueChangeMode(ValueChangeMode.LAZY);

        setValue(initialValue);
        add(new HorizontalLayout(fields.toArray(NumberField[]::new)));
        addClassName("duration-field");
    }

    private NumberField createPartField(String suffix, @Nullable Double maximum, @Nullable NumberField nextField) {
        var field = new NumberField();
        field.setSuffixComponent(new NativeLabel(suffix));
        field.setPlaceholder("_ _");
        field.setStep(1);
        field.setMin(0);
        if (maximum != null) {
            field.setMax(maximum + 1);
        }

        field.addValueChangeListener(event -> {
            var value = event.getValue();
            if (event.isFromClient()
                    && value != null
                    && maximum != null
                    && nextField != null) {
                var nextValue = nextField.getOptionalValue().orElse(0d);
                if (value == maximum + 1) {
                    field.setValue(0d);
                    nextField.setValue(nextValue + 1);
                } else if (value == 0d && nextValue > 0) {
                    field.setValue(maximum);
                    nextField.setValue(nextValue - 1);
                }
            }

            var invalid = isInvalid();
            setInvalid(invalid);
            if (!invalid) {
                setModelValue(generateModelValue(), true);
            }
        });

        return field;
    }

    @Override
    protected YearToSecond generateModelValue() {
        var value = new YearToSecond(
                new YearToMonth(
                        safeInt(years.getValue()),
                        safeInt(months.getValue())
                ),
                new DayToSecond(
                        safeInt(days.getValue()),
                        safeInt(hours.getValue()),
                        safeInt(minutes.getValue()),
                        safeInt(seconds.getValue())
                )
        );

        if (value.equals(EMPTY)) {
            return null;
        }

        return value;
    }

    @Override
    protected void setPresentationValue(@Nullable YearToSecond value) {
        if (value == null) {
            fields.forEach(NumberField::clear);
            return;
        }

        years.setValue((double) value.getYears());
        months.setValue((double) value.getMonths());
        days.setValue((double) value.getDays());
        hours.setValue((double) value.getHours());
        minutes.setValue((double) value.getMinutes());
        seconds.setValue((double) value.getSeconds());
    }

    @Override
    public void setReadOnly(boolean readOnly) {
        super.setReadOnly(readOnly);

        fields.forEach(field -> field.setReadOnly(readOnly));
    }

    private int safeInt(@Nullable Double value) {
        return value == null ? 0 : value.intValue();
    }

    @Override
    public void setValueChangeMode(ValueChangeMode valueChangeMode) {
        this.valueChangeMode = valueChangeMode;
        fields.forEach(field -> field.setValueChangeMode(valueChangeMode));
    }

    @Override
    public boolean isInvalid() {
        return fields.stream().anyMatch(NumberField::isInvalid);
    }

}
