package vallterra.bookkeeper.ui.component;

import com.vaadin.flow.component.textfield.TextArea;
import jakarta.annotation.Nullable;

import java.util.Objects;

public class ReadOnlyTextarea extends TextArea {

    public ReadOnlyTextarea(@Nullable Object value) {
        setValue(Objects.toString(value, ""));
        setReadOnly(true);
        setWidthFull();
        addClassName("bookkeeper-text-area");
    }

    public ReadOnlyTextarea(@Nullable Object value, String label) {
        this(value);
        setLabel(label);
    }

}
