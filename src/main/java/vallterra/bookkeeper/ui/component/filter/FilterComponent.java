package vallterra.bookkeeper.ui.component.filter;

import com.vaadin.flow.component.AbstractField;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasAriaLabel;
import com.vaadin.flow.component.HasPlaceholder;
import com.vaadin.flow.component.InputNotifier;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.shared.InputField;
import com.vaadin.flow.data.value.HasValueChangeMode;
import jakarta.annotation.Nullable;
import org.jooq.Condition;
import org.jooq.TableField;
import vallterra.bookkeeper.backend.debounce.Debouncer;
import vallterra.bookkeeper.backend.util.BookkeeperCaseUtils;

public interface FilterComponent<TComponent extends Component, TValue>
        extends InputNotifier, HasValueChangeMode, HasPlaceholder, HasAriaLabel,
        InputField<AbstractField.ComponentValueChangeEvent<TComponent, TValue>, TValue> {

    @Nullable
    Condition getCondition();

    Component getComponent();

    default void setupLabel(TableField<?, ?> field, FilterLabelPosition filterLabelPosition) {
        var label = BookkeeperCaseUtils.snakeCaseToTitleCase(field.getName());
        setAriaLabel(field.getName());
        switch (filterLabelPosition) {
            case NONE -> setLabel(null);
            case TOP -> setLabel(label);
            case PLACEHOLDER -> setPlaceholder(label);
            case BOTTOM -> setHelperText(label);
            case RIGHT -> {
                var labelComponent = new NativeLabel(label);
                labelComponent.setFor(getComponent());

                getComponent().getElement().appendChild(labelComponent.getElement());
            }
        }
    }

    default void addDebouncedValueChangeListener(Debouncer debouncer,
                                                 ValueChangeListener<AbstractField.ComponentValueChangeEvent<TComponent, TValue>> listener) {
        addValueChangeListener(event -> event.getSource().getUI().ifPresent(ui ->
                debouncer.call(() -> ui.access(() -> listener.valueChanged(event)))));
        getComponent().addDetachListener(_ -> debouncer.cancel());
    }

}
