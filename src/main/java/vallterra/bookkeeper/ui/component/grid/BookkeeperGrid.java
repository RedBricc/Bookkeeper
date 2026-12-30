package vallterra.bookkeeper.ui.component.grid;

import com.helger.commons.datetime.OffsetDate;
import com.vaadin.flow.component.AbstractField;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValue.ValueChangeListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.component.icon.IconFactory;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.ThemableLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.renderer.LocalDateRenderer;
import com.vaadin.flow.data.renderer.LocalDateTimeRenderer;
import com.vaadin.flow.data.renderer.Renderer;
import com.vaadin.flow.data.renderer.TextRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.function.ValueProvider;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.RouterLink;
import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.jooq.Condition;
import org.jooq.Record;
import org.jooq.Table;
import org.jooq.TableField;
import org.jooq.types.YearToSecond;
import org.springframework.scheduling.TaskScheduler;
import vallterra.bookkeeper.backend.debounce.Debouncer;
import vallterra.bookkeeper.backend.provider.JooqDataProvider;
import vallterra.bookkeeper.backend.util.BookkeeperCaseUtils;
import vallterra.bookkeeper.backend.util.BookkeeperDateTimeUtils;
import vallterra.bookkeeper.ui.component.ReadOnlyTextarea;
import vallterra.bookkeeper.ui.component.VallterraExternalLink;
import vallterra.bookkeeper.ui.component.filter.FilterComponent;
import vallterra.bookkeeper.ui.component.filter.component.DateFilter;
import vallterra.bookkeeper.ui.component.filter.component.DurationFilter;
import vallterra.bookkeeper.ui.component.filter.component.MultiComboBoxFilter;
import vallterra.bookkeeper.ui.component.filter.component.NumberFilter;
import vallterra.bookkeeper.ui.component.filter.component.TextFilter;
import vallterra.bookkeeper.ui.component.filter.component.ToggleableDateRangeFilter;
import vallterra.bookkeeper.ui.component.filter.component.ToggleableDurationRangeFilter;
import vallterra.bookkeeper.ui.component.filter.component.ToggleableNumberRangeFilter;
import vallterra.bookkeeper.ui.data.GridContext;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

@Slf4j
public class BookkeeperGrid<R extends Record> extends Grid<R> {

    private static final String DATE_PATTERN = DateFormatUtils.ISO_8601_EXTENDED_DATE_FORMAT.getPattern();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);
    private static final DateTimeFormatter OFFSET_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm ZZ");

    private final boolean shouldIncludeHeaderFilters;
    private final boolean isSortable;
    private final TaskScheduler taskScheduler;

    private final JooqDataProvider<R, Void> dataProvider;
    private final List<Runnable> filterSetListeners = new ArrayList<>();
    private final List<Runnable> allFiltersClearListeners = new ArrayList<>();
    private final List<Runnable> clearConditionsListeners = new ArrayList<>();
    private final HeaderRow filterRow;

    public BookkeeperGrid(Table<R> table,
                          GridContext gridContext,
                          boolean shouldIncludeHeaderFilters,
                          boolean isSortable) {
        super();

        this.shouldIncludeHeaderFilters = shouldIncludeHeaderFilters;
        this.isSortable = isSortable;
        this.taskScheduler = gridContext.taskScheduler();
        this.dataProvider = gridContext.createDataProvider(table);

        getDataCommunicator().enablePushUpdates(gridContext.applicationTaskExecutor());

        setSizeFull();
        setDataProvider(dataProvider);

        filterRow = addFirstHeaderRow();

        addClassName("bookkeeper-grid");
        addThemeVariants(
                GridVariant.LUMO_ROW_STRIPES,
                GridVariant.LUMO_NO_ROW_BORDERS,
                GridVariant.LUMO_COMPACT
        );

        setColumnReorderingAllowed(true);
    }

    public void refreshAll() {
        dataProvider.refreshAll();
        Notification.show(
                "Data refreshed",
                3000,
                Notification.Position.BOTTOM_END
        )
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void applyCondition(UUID id, @Nullable Condition condition) {
        if (condition == null) {
            removeCondition(id);
            return;
        }

        dataProvider.applyCondition(id, condition);

        filterSetListeners.forEach(Runnable::run);
    }

    private void removeCondition(UUID id) {
        dataProvider.removeCondition(id);

        if (!dataProvider.hasConditions()) {
            allFiltersClearListeners.forEach(Runnable::run);
        }
    }

    public void clearConditions() {
        dataProvider.clearConditions();

        clearConditionsListeners.forEach(Runnable::run);
        allFiltersClearListeners.forEach(Runnable::run);
    }

    public <C extends Component, V> void registerFilter(FilterComponent<C, V> filter) {
        var id = dataProvider.registerCondition(filter.getCondition());
        ValueChangeListener<AbstractField.ComponentValueChangeEvent<C, V>> listener = _ -> applyCondition(id, filter.getCondition());

        clearConditionsListeners.add(filter::clear);
        if (filter.getValueChangeMode() == ValueChangeMode.EAGER) {
            filter.addValueChangeListener(listener);
            return;
        }

        var debouncer = new Debouncer(taskScheduler, Duration.ofMillis(400));
        filter.addDebouncedValueChangeListener(debouncer, listener);
    }

    public void addFixedCondition(Condition condition) {
        dataProvider.addFixedCondition(condition);
    }

    public Column<R> addFixedSizeColumn(TableField<R, ?> tableField) {
        return addFixedSizeColumn(tableField, false);
    }

    public Column<R> addFixedSizeColumn(TableField<R, ?> tableField, boolean shouldUseAlternativeFilter) {
        return addFixedSizeColumn(
                tableField,
                150,
                shouldUseAlternativeFilter
        );
    }

    private Column<R> addFixedSizeColumn(TableField<R, ?> tableField,
                                         int width,
                                         boolean shouldUseAlternativeFilter) {
        return addColumn(tableField, shouldUseAlternativeFilter)
                .setFlexGrow(0)
                .setAutoWidth(false)
                .setWidth(width + "px");
    }

    public void addFrozenColumn(TableField<R, ?> tableField, boolean shouldUseAlternativeFilter) {
        addFixedSizeColumn(
                tableField,
                100,
                shouldUseAlternativeFilter
        )
                .setFrozen(true);
    }

    public <V extends Component & ThemableLayout> void addFixedRouteColumn(TableField<R, ?> labelField, Class<V> target) {
        addFixedSizeColumn(labelField)
                .setRenderer(new ComponentRenderer<>(row -> new RouterLink(Objects.toString(row.get(labelField), ""), target)));
    }

    public <I, V extends Component & HasUrlParameter<I>> void addRouteColumn(TableField<R, ?> labelField,
                                                                             TableField<R, I> idField,
                                                                             Class<V> target) {
        addColumn(labelField)
                .setRenderer(new ComponentRenderer<>(v ->
                        new RouterLink(
                                Objects.toString(v.get(labelField), ""),
                                target,
                                v.get(idField)
                        )));
    }

    public <V> void addTextAreaColumn(TableField<R, V> tableField) {
        addColumn(tableField, false)
                .setRenderer(new ComponentRenderer<>(item -> new ReadOnlyTextarea(tableField.getValue(item))))
                .setSortable(false);
    }

    public <V> void addVallterraLinkColumn(TableField<R, V> pathTableField) {
        addVallterraLinkColumn(pathTableField, "/");
    }

    public <V> Column<R> addVallterraLinkColumn(TableField<R, V> slugTableField, String path) {
        return addFixedSizeColumn(slugTableField, false)
                .setRenderer(new ComponentRenderer<>(item -> new VallterraExternalLink(
                        Objects.toString(slugTableField.getValue(item), ""),
                        path
                )));
    }

    public <V> Column<R> addColumn(TableField<R, V> tableField) {
        return addColumn(tableField, false);
    }

    @SuppressWarnings("unchecked") // The generated field type is checked before each cast.
    public <V> Column<R> addColumn(TableField<R, V> tableField, boolean shouldUseAlternativeFilter) {
        var header = BookkeeperCaseUtils.snakeCaseToTitleCase(tableField.getName());
        var column = addColumn(tableField::getValue, header)
                .setSortProperty(tableField.getName());

        switch (tableField.getType()) {
            case Class<V> c when c == Boolean.class -> {
                // In Party uses the default renderer and has no filter.
            }
            case Class<V> c when c == String.class ->
                    applyStringHeaderFilter(
                            (TableField<R, String>) tableField,
                            shouldUseAlternativeFilter,
                            column
                    );
            case Class<V> c when c == YearToSecond.class -> {
                var durationField = (TableField<R, YearToSecond>) tableField;
                applyDurationHeaderFilter(
                        durationField,
                        shouldUseAlternativeFilter,
                        column
                );

                var renderer = new TextRenderer<R>(item -> {
                    var value = durationField.getValue(item);

                    return value == null ? null : BookkeeperDateTimeUtils.formatDuration(value);
                });
                column.setRenderer(renderer)
                        .setPartNameGenerator(_ -> "end-aligned clipped")
                        .setTextAlign(ColumnTextAlign.END)
                        .setFlexGrow(0)
                        .setAutoWidth(false)
                        .setWidth("330px");
            }
            case Class<V> c when Temporal.class.isAssignableFrom(c) -> {
                var temporalField = (TableField<R, ? extends Temporal>) tableField;
                applyTemporalHeaderFilter(
                        temporalField,
                        shouldUseAlternativeFilter,
                        column
                );

                column.setRenderer(temporalRenderer(temporalField));
            }
            case Class<V> c when Number.class.isAssignableFrom(c) -> {
                applyNumberHeaderFilter(
                        (TableField<R, ? extends Number>) tableField,
                        shouldUseAlternativeFilter,
                        column
                );

                column.setPartNameGenerator(_ -> "end-aligned clipped")
                        .setTextAlign(ColumnTextAlign.END);
            }
            default -> log.warn("Unsupported column type: {}", tableField.getType());
        }

        return column;
    }

    private Renderer<R> temporalRenderer(TableField<R, ? extends Temporal> field) {
        var type = field.getType();
        if (type == LocalDate.class) {
            return new LocalDateRenderer<>(row -> (LocalDate) row.get(field), DATE_PATTERN);
        }

        if (type == LocalDateTime.class) {
            return new LocalDateTimeRenderer<>(row -> (LocalDateTime) row.get(field), "yyyy-MM-dd HH:mm");
        }

        if (type != OffsetDate.class && type != OffsetDateTime.class) {
            throw new IllegalArgumentException("Unsupported temporal column type: " + type);
        }

        var formatter = type == OffsetDate.class ? DATE_FORMATTER : OFFSET_DATE_TIME_FORMATTER;

        return new TextRenderer<>(row -> {
            var value = row.get(field);

            return value == null ? null : formatter.format(value);
        });
    }

    private void applyTemporalHeaderFilter(TableField<R, ? extends Temporal> tableField,
                                           boolean shouldUseAlternativeFilter,
                                           Column<R> column) {
        if (!shouldIncludeHeaderFilters) {
            return;
        }

        addHeaderFilter(
                shouldUseAlternativeFilter ? new DateFilter(tableField) : new ToggleableDateRangeFilter(tableField),
                column
        );
    }

    private void applyStringHeaderFilter(TableField<R, String> tableField,
                                         boolean shouldUseAlternativeFilter,
                                         Column<R> column) {
        if (!shouldIncludeHeaderFilters) {
            return;
        }

        addHeaderFilter(
                shouldUseAlternativeFilter
                        ? new MultiComboBoxFilter<>(tableField, dataProvider.findDistinctValues(tableField))
                        : new TextFilter(tableField),
                column
        );
    }

    private void applyDurationHeaderFilter(TableField<R, YearToSecond> tableField,
                                           boolean shouldUseAlternativeFilter,
                                           Column<R> column) {
        if (!shouldIncludeHeaderFilters) {
            return;
        }

        addHeaderFilter(
                shouldUseAlternativeFilter
                        ? new DurationFilter(tableField)
                        : new ToggleableDurationRangeFilter(tableField),
                column
        );
    }

    private void applyNumberHeaderFilter(TableField<R, ? extends Number> tableField,
                                         boolean shouldUseAlternativeFilter,
                                         Column<R> column) {
        if (!shouldIncludeHeaderFilters) {
            return;
        }

        addHeaderFilter(
                shouldUseAlternativeFilter
                        ? new NumberFilter(tableField)
                        : new ToggleableNumberRangeFilter(tableField),
                column
        );
    }

    private void addHeaderFilter(FilterComponent<?, ?> filter, Column<R> column) {
        filter.addClassName("grid-header-filter");

        registerFilter(filter);

        filterRow.getCell(column).setComponent(filter.getComponent());
    }

    public Column<R> addColumn(ValueProvider<R, ?> valueProvider, String header) {
        return addColumn(valueProvider)
                .setHeader(header);
    }

    public Column<R> addColumn(ValueProvider<R, ?> valueProvider) {
        return super.addColumn(valueProvider)
                .setAutoWidth(true)
                .setSortable(isSortable)
                .setResizable(true);
    }

    public <V> Column<R> addDetailsToggleColumn(TableField<R, V> tableField, boolean shouldUseAlternativeFilter) {
        return addToggleableIconButtonColumn(
                tableField,
                shouldUseAlternativeFilter,
                VaadinIcon.ANGLE_RIGHT,
                VaadinIcon.ANGLE_DOWN,
                item -> () -> setDetailsVisible(item, !isDetailsVisible(item)),
                this::isDetailsVisible
        )
                .setFlexGrow(0)
                .setAutoWidth(false)
                .setWidth("100px")
                .setFrozen(true);
    }

    public <V> Column<R> addToggleableIconButtonColumn(TableField<R, V> tableField,
                                                       boolean shouldUseAlternativeFilter,
                                                       IconFactory restIconFactory,
                                                       IconFactory activeIconFactory,
                                                       Function<R, Runnable> clickListener,
                                                       Function<R, Boolean> activeCondition) {
        return addColumn(tableField, shouldUseAlternativeFilter)
                .setRenderer(new ComponentRenderer<>(item -> {
                    var button = new Button(Objects.toString(tableField.getValue(item), ""));

                    button.setIcon(activeCondition.apply(item) ? activeIconFactory.create() : restIconFactory.create());
                    button.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON);
                    button.addThemeName("width-full body-text-label");
                    button.addClickListener(_ -> clickListener.apply(item).run());

                    return button;
                }));
    }

    public void addOnFilterSetListener(Runnable listener) {
        filterSetListeners.add(listener);
    }

    public void addOnAllFiltersClearListener(Runnable listener) {
        allFiltersClearListeners.add(listener);
    }

}
