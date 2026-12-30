package vallterra.bookkeeper.ui.component.grid;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.validation.annotation.Validated;
import vallterra.bookkeeper.ui.data.GridContext;

@Validated
public class BookkeeperGridLayout<R extends Record> extends VerticalLayout {

    private final HorizontalLayout actions = new HorizontalLayout();
    private final BookkeeperGrid<R> grid;

    public BookkeeperGridLayout(@NotNull Table<R> table, @NotNull GridContext gridContext, @NotBlank String title) {
        this(
                table,
                gridContext,
                title,
                true,
                DisplayMode.DEFAULT
        );
    }

    public BookkeeperGridLayout(@NotNull Table<R> table,
                                @NotNull GridContext gridContext,
                                @NotBlank String title,
                                boolean shouldIncludeHeaderFilters,
                                @NotNull DisplayMode displayMode) {
        setSizeFull();

        grid = new BookkeeperGrid<>(
                table,
                gridContext,
                shouldIncludeHeaderFilters,
                displayMode == DisplayMode.DEFAULT
        );

        var body = new HorizontalLayout(grid);
        body.setSizeFull();
        add(buildHeader(title, displayMode), body);

        if (displayMode == DisplayMode.DETAILS) {
            grid.setAllRowsVisible(true);
            grid.addThemeName("details");
        }
    }

    private HorizontalLayout buildHeader(String title, DisplayMode displayMode) {
        var refresh = createHeaderButton(
                VaadinIcon.REFRESH,
                "Refresh",
                displayMode
        );
        refresh.addClickListener(_ -> grid.refreshAll());

        var clear = createHeaderButton(
                VaadinIcon.CLOSE,
                "Clear filters",
                displayMode
        );
        clear.setVisible(false);
        clear.addClickListener(_ -> grid.clearConditions());
        grid.addOnFilterSetListener(() -> clear.setVisible(true));
        grid.addOnAllFiltersClearListener(() -> clear.setVisible(false));

        var buttons = new HorizontalLayout(refresh, clear);
        buttons.setSpacing(false);
        buttons.setAlignItems(Alignment.CENTER);

        var heading = switch (displayMode) {
            case DEFAULT -> new H2(title);
            case DETAILS -> new H3(title);
        };
        var header = new HorizontalLayout(new HorizontalLayout(heading, buttons), actions);
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);

        return header;
    }

    private Button createHeaderButton(VaadinIcon icon, String tooltip, DisplayMode displayMode) {
        var button = new Button(icon.create());
        button.setTooltipText(tooltip);
        button.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        button.getStyle().setMargin("0");

        if (displayMode == DisplayMode.DETAILS) {
            button.addThemeVariants(ButtonVariant.LUMO_SMALL);
        }

        return button;
    }

    public BookkeeperGrid<R> grid() {
        return grid;
    }

    protected void addActionComponent(Component action) {
        actions.add(action);
    }

    public enum DisplayMode {
        DEFAULT,
        DETAILS,
    }

}
