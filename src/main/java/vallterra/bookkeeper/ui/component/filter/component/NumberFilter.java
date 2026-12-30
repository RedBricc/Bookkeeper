package vallterra.bookkeeper.ui.component.filter.component;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.data.value.ValueChangeMode;
import jakarta.annotation.Nullable;
import org.jooq.Condition;
import org.jooq.TableField;
import vallterra.bookkeeper.ui.component.filter.FilterComponent;
import vallterra.bookkeeper.ui.component.filter.FilterLabelPosition;

import static org.jooq.impl.DSL.val;

public class NumberFilter extends NumberField
        implements FilterComponent<NumberField, Double> {

    private final TableField<?, ? extends Number> field;

    public NumberFilter(TableField<?, ? extends Number> field) {
        this(field, FilterLabelPosition.TOP);
    }

    public NumberFilter(TableField<?, ? extends Number> field, FilterLabelPosition filterLabelPosition) {
        this.field = field;
        setupLabel(field, filterLabelPosition);
        setTooltipText("Enter a number to filter by (inclusive)");
        setValueChangeMode(ValueChangeMode.LAZY);
        setMinWidth("40px");
    }

    @Override
    public Component getComponent() {
        return this;
    }

    @Override
    @Nullable
    public Condition getCondition() {
        return getValue() == null ? null : equalTo(field, getValue());
    }

    private <N extends Number> Condition equalTo(TableField<?, N> field, Double value) {
        return field.eq(val(value, field));
    }

}
