package vallterra.bookkeeper.ui.component.filter.component;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import jakarta.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.jooq.Condition;
import org.jooq.TableField;
import vallterra.bookkeeper.ui.component.filter.FilterComponent;
import vallterra.bookkeeper.ui.component.filter.FilterLabelPosition;

public class TextFilter extends TextField
        implements FilterComponent<TextField, String> {

    private final TableField<?, String> field;
    private final boolean isCaseSensitive;

    public TextFilter(TableField<?, String> field) {
        this(
                field,
                FilterLabelPosition.TOP,
                false
        );
    }

    public TextFilter(TableField<?, String> field, FilterLabelPosition filterLabelPosition, boolean isCaseSensitive) {
        this.field = field;
        this.isCaseSensitive = isCaseSensitive;

        setupLabel(field, filterLabelPosition);
        setValueChangeMode(ValueChangeMode.LAZY);
    }

    @Override
    public Component getComponent() {
        return this;
    }

    @Override
    @Nullable
    public Condition getCondition() {
        if (StringUtils.isBlank(getValue())) {
            return null;
        }

        var text = getValue().trim();

        return isCaseSensitive ? field.contains(text) : field.containsIgnoreCase(text);
    }

}
