package vallterra.bookkeeper.ui.component.filter.component;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.data.value.ValueChangeMode;
import jakarta.annotation.Nullable;
import lombok.Getter;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.TableField;
import vallterra.bookkeeper.ui.component.filter.FilterComponent;
import vallterra.bookkeeper.ui.component.filter.FilterLabelPosition;
import vallterra.bookkeeper.ui.component.filter.FilterMode;
import vallterra.bookkeeper.ui.component.filter.ToggleableFilterComponent;

import java.util.function.Supplier;

import static org.jooq.impl.DSL.val;

abstract class ToggleableRangeFilter<T extends Comparable<? super T>, V> extends CustomField<V>
        implements ToggleableFilterComponent<CustomField<V>, V> {

    private final Field<?> field;
    private final FilterComponent<?, T> lower;
    private final FilterComponent<?, T> upper;
    private final Button toggleButton = new Button();

    private FilterMode filterMode;

    @Getter
    private ValueChangeMode valueChangeMode;

    protected ToggleableRangeFilter(TableField<?, ?> field,
                                    FilterLabelPosition labelPosition,
                                    FilterMode mode,
                                    String type,
                                    Supplier<FilterComponent<?, T>> inputFactory) {
        this.field = field;
        setupLabel(field, labelPosition);

        lower = createInput(inputFactory, type);
        upper = createInput(inputFactory, type);
        toggleButton.addClickListener(_ -> toggle());
        toggleButton.addThemeName("filter");

        setValueChangeMode(ValueChangeMode.LAZY);
        setFilterMode(mode);

        // CSS reverses the row to put the toggle at the trailing edge.
        var layout = new HorizontalLayout(
                toggleButton,
                upper.getComponent(),
                lower.getComponent()
        );
        layout.addClassNames("toggleable-range-filter", "toggleable-" + type + "-range-filter");
        add(layout);
    }

    private FilterComponent<?, T> createInput(Supplier<FilterComponent<?, T>> factory, String type) {
        var input = factory.get();
        input.addValueChangeListener(_ -> updateValue());
        input.addClassNames("toggleable-range-input", "toggleable-" + type + "-range-input");

        return input;
    }

    @Override
    public Component getComponent() {
        return this;
    }

    @Override
    @Nullable
    public Condition getCondition() {
        return switch (filterMode) {
            case EQUAL -> lower.getCondition();
            case RANGE -> rangeCondition(field);
        };
    }

    @Nullable
    private <F> Condition rangeCondition(Field<F> field) {
        var start = lower.getValue();
        var end = upper.getValue();
        if (start == null) {
            return end == null ? null : field.le(val(end, field));
        }

        var minimum = val(start, field);
        if (end == null || start.compareTo(end) > 0) {
            return field.ge(minimum);
        }

        if (start.equals(end)) {
            return field.eq(minimum);
        }

        return field.between(minimum, val(end, field));
    }

    @Override
    public void setFilterMode(FilterMode mode) {
        filterMode = mode;
        var isRange = mode == FilterMode.RANGE;
        upper.getComponent().setVisible(isRange);
        toggleButton.setIcon(isRange ? VaadinIcon.ADJUST.create() : VaadinIcon.CIRCLE.create());
        toggleButton.setTooltipText(isRange ? "Switch to exact match mode" : "Switch to range mode");

        setModelValue(generateModelValue(), false);
    }

    @Override
    public void toggle() {
        setFilterMode(switch (filterMode) {
            case EQUAL -> FilterMode.RANGE;
            case RANGE -> FilterMode.EQUAL;
        });
    }

    @Override
    public void setValueChangeMode(ValueChangeMode mode) {
        valueChangeMode = mode;
        lower.setValueChangeMode(mode);
        upper.setValueChangeMode(mode);
    }

    @Override
    public void setValue(@Nullable V value) {
        setPresentationValue(value);
    }

    @Override
    protected void setPresentationValue(@Nullable V value) {
        if (value == null) {
            lower.clear();
            upper.clear();
            return;
        }

        showRange(value);
    }

    protected void setBounds(T start, T end) {
        lower.setValue(start);
        upper.setValue(end);
    }

    @Override
    protected V generateModelValue() {
        var start = lower.getValue();
        return switch (filterMode) {
            case EQUAL -> start == null ? null : range(start, start);
            case RANGE -> range(start, upper.getValue());
        };
    }

    protected abstract void showRange(V value);

    protected abstract V range(@Nullable T start, @Nullable T end);

}
