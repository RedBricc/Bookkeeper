package vallterra.bookkeeper.ui.data;

import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;
import vallterra.bookkeeper.backend.provider.JooqDataProvider;

@Component
public record GridContext(
        DSLContext db,
        TaskScheduler taskScheduler,
        @Qualifier("applicationTaskExecutor")
        AsyncTaskExecutor applicationTaskExecutor
) {

    public <R extends Record> JooqDataProvider<R, Void> createDataProvider(Table<R> table) {
        return new JooqDataProvider<>(db, table);
    }

}
