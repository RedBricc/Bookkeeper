package vallterra.bookkeeper.backend.provider;

import com.vaadin.flow.data.provider.AbstractBackEndDataProvider;
import com.vaadin.flow.data.provider.Query;
import com.vaadin.flow.data.provider.QuerySortOrder;
import com.vaadin.flow.data.provider.SortDirection;
import jakarta.annotation.Nullable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.SortField;
import org.jooq.Table;
import org.jooq.TableField;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static org.jooq.impl.DSL.noCondition;

@RequiredArgsConstructor
public class JooqDataProvider<R extends Record, F> extends AbstractBackEndDataProvider<R, F> {

    private final DSLContext db;

    @Getter
    private final Table<R> table;

    private final Map<UUID, Condition> conditionMap = new HashMap<>();
    private Condition fixedConditions = noCondition();

    public <T> List<T> findDistinctValues(TableField<R, T> field) {
        return db.selectDistinct(field)
                .from(table)
                .fetch(field);
    }

    @Override
    protected Stream<R> fetchFromBackEnd(Query<R, F> query) {
        if (query.getFilter().isPresent()) {
            throw new IllegalArgumentException("Filtering is not supported. Use registerCondition() instead.");
        }

        var orderBy = query.getSortOrders().stream()
                .map(this::toSortField)
                .toList();

        return db.selectFrom(table)
                .where(conditionMap.values())
                .and(fixedConditions)
                .orderBy(orderBy)
                .offset(query.getOffset())
                .limit(query.getLimit())
                .fetch()
                .stream();
    }

    @Override
    protected int sizeInBackEnd(Query<R, F> query) {
        return db.selectCount()
                .from(table)
                .where(conditionMap.values())
                .and(fixedConditions)
                .fetchSingleInto(Integer.class);
    }

    private SortField<?> toSortField(QuerySortOrder order) {
        var field = table.field(order.getSorted());
        if (field == null) {
            throw new IllegalArgumentException("Field " + order.getSorted() + " not found");
        }

        return order.getDirection() == SortDirection.DESCENDING ? field.desc() : field.asc();
    }

    /**
     * Adds a condition to the data provider without refreshing the data.
     * To apply the condition, call {@link #refreshAll()} or use {@link #applyCondition(UUID, Condition)}.
     * If the condition is {@code  null}, a new ID will be generated without adding anything to the data provider.
     *
     * @param condition the condition to add
     * @return a unique identifier for the condition that can be used to update or remove it later
     */
    public UUID registerCondition(@Nullable Condition condition) {
        var id = UUID.randomUUID();

        if (condition != null) {
            conditionMap.put(id, condition);
        }

        return id;
    }

    /**
     * Updates the condition with the given ID and refreshes the data.
     *
     * @param id        the unique identifier of the condition to update
     * @param condition the new condition to apply
     */
    public void applyCondition(UUID id, Condition condition) {
        conditionMap.put(id, condition);
        refreshAll();
    }

    /**
     * Removes the condition with the given ID and refreshes the data.
     *
     * @param id the unique identifier of the condition to remove
     */
    public void removeCondition(UUID id) {
        conditionMap.remove(id);
        refreshAll();
    }

    /**
     * Clears all conditions and refreshes the data.
     */
    public void clearConditions() {
        clearConditions(true);
    }

    /**
     * Clears all conditions and optionally refreshes the data.
     */
    public void clearConditions(boolean shouldRefresh) {
        conditionMap.clear();

        if (shouldRefresh) {
            refreshAll();
        }
    }

    /**
     * Checks if there are any conditions applied to the data provider.
     * This does not include fixed conditions added with {@link #addFixedCondition(Condition)}.
     *
     * @return true if there are conditions, false otherwise
     */
    public boolean hasConditions() {
        return !conditionMap.isEmpty();
    }

    /**
     * Adds fixed condition to the data provider.
     * This condition is always applied to the data provider and will not be cleared by {@link #clearConditions()}.
     * This will not refresh the data automatically as fixed conditions are typically applied during initialization.
     *
     * @param condition the fixed condition to set
     */
    public void addFixedCondition(Condition condition) {
        fixedConditions = fixedConditions.and(condition);
    }

    /**
     * Clear all fixed conditions and optionally refresh the data.
     * This will not affect the conditions registered with {@link #registerCondition(Condition)}.
     */
    public void clearFixedConditions(boolean shouldRefresh) {
        fixedConditions = noCondition();

        if (shouldRefresh) {
            refreshAll();
        }
    }

}
