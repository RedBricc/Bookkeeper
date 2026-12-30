package vallterra.bookkeeper.ui.component.filter.component;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.data.value.ValueChangeMode;
import jakarta.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;
import org.jooq.Condition;
import org.jooq.TableField;
import org.jooq.impl.DSL;
import vallterra.bookkeeper.ui.component.filter.FilterComponent;
import vallterra.bookkeeper.ui.component.filter.FilterLabelPosition;

import java.time.LocalDate;
import java.time.temporal.Temporal;

public class DateFilter extends DatePicker
        implements FilterComponent<DatePicker, LocalDate> {

    private final TableField<?, ? extends Temporal> field;

    @Getter
    @Setter
    private ValueChangeMode valueChangeMode;

    public DateFilter(TableField<?, ? extends Temporal> field) {
        this(field, FilterLabelPosition.TOP);
    }

    public DateFilter(TableField<?, ? extends Temporal> field, FilterLabelPosition filterLabelPosition) {
        this.field = field;
        setupLabel(field, filterLabelPosition);

        setClearButtonVisible(true);

        setValueChangeMode(ValueChangeMode.LAZY);
    }

    @Override
    @Nullable
    public Condition getCondition() {
        return getValue() == null ? null : DSL.cast(field, LocalDate.class).eq(getValue());
    }

    @Override
    public Component getComponent() {
        return this;
    }

}
