package vallterra.bookkeeper.ui.component.filter.component;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.data.value.ValueChangeMode;
import jakarta.annotation.Nullable;
import org.jooq.Condition;
import org.jooq.TableField;
import org.jooq.types.YearToSecond;
import vallterra.bookkeeper.ui.component.field.DurationField;
import vallterra.bookkeeper.ui.component.filter.FilterComponent;
import vallterra.bookkeeper.ui.component.filter.FilterLabelPosition;

public class DurationFilter extends DurationField
        implements FilterComponent<CustomField<YearToSecond>, YearToSecond> {

    private final TableField<?, YearToSecond> field;

    public DurationFilter(TableField<?, YearToSecond> field) {
        this(field, FilterLabelPosition.TOP);
    }

    public DurationFilter(TableField<?, YearToSecond> field, FilterLabelPosition filterLabelPosition) {
        this.field = field;
        setupLabel(field, filterLabelPosition);

        setClearButtonVisible(true);
        setValueChangeMode(ValueChangeMode.LAZY);
    }

    @Override
    @Nullable
    public Condition getCondition() {
        return getValue() == null ? null : field.eq(getValue());
    }

    @Override
    public Component getComponent() {
        return this;
    }

}
