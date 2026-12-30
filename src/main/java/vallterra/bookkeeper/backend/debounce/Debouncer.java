package vallterra.bookkeeper.backend.debounce;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.TaskScheduler;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ScheduledFuture;

/** Run the first change immediately and the latest change after the quiet period. */
@RequiredArgsConstructor
public final class Debouncer {

    private final TaskScheduler taskScheduler;
    private final Duration delay;

    private ScheduledFuture<?> pending;
    private long revision;

    public void call(Runnable task) {
        Objects.requireNonNull(task);

        if (scheduleLatest(task)) {
            task.run();
        }
    }

    private synchronized boolean scheduleLatest(Runnable task) {
        var shouldRunImmediately = pending == null;
        cancel();

        var scheduledRevision = revision;
        var deadline = taskScheduler.getClock().instant().plus(delay);
        pending = taskScheduler.schedule(() -> runLatest(scheduledRevision, task), deadline);

        return shouldRunImmediately;
    }

    private void runLatest(long scheduledRevision, Runnable task) {
        synchronized (this) {
            // Cancellation can race with a callback that the scheduler has already dispatched.
            if (scheduledRevision != revision) {
                return;
            }

            pending = null;
        }

        task.run();
    }

    public synchronized void cancel() {
        revision++;
        if (pending != null) {
            pending.cancel(false);
            pending = null;
        }
    }

}
