package vallterra.bookkeeper.ui.component.filter.component;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.data.value.ValueChangeMode;
import jakarta.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;
import org.jooq.Condition;
import org.jooq.TableField;
import vallterra.bookkeeper.ui.component.filter.FilterComponent;
import vallterra.bookkeeper.ui.component.filter.FilterLabelPosition;

import java.util.List;
import java.util.Set;

public class MultiComboBoxFilter<T> extends MultiSelectComboBox<T>
        implements FilterComponent<MultiSelectComboBox<T>, Set<T>> {

    private final TableField<?, T> field;

    @Getter
    @Setter
    private ValueChangeMode valueChangeMode;

    public MultiComboBoxFilter(TableField<?, T> field, List<T> items) {
        this(
                field,
                items,
                FilterLabelPosition.TOP
        );
    }

    public MultiComboBoxFilter(TableField<?, T> field, List<T> items, FilterLabelPosition filterLabelPosition) {
        this.field = field;
        setupLabel(field, filterLabelPosition);
        setItems(items);
        setValueChangeMode(ValueChangeMode.LAZY);
    }

    @Override
    @Nullable
    public Condition getCondition() {
        return getValue().isEmpty() ? null : field.in(getValue());
    }

    @Override
    public Component getComponent() {
        return this;
    }

}
