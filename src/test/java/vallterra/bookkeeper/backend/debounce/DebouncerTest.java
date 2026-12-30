package vallterra.bookkeeper.backend.debounce;

import org.junit.jupiter.api.Test;
import org.springframework.scheduling.TaskScheduler;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.concurrent.ScheduledFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DebouncerTest {

    @Test
    void ignoresSupersededAndCancelledCallbacksEvenIfAlreadyDispatched() {
        var clock = Clock.fixed(Instant.EPOCH, ZoneOffset.UTC);
        var delay = Duration.ofMillis(400);
        var callbacks = new ArrayList<Runnable>();
        var taskScheduler = mock(TaskScheduler.class);
        when(taskScheduler.getClock()).thenReturn(clock);
        when(taskScheduler.schedule(any(Runnable.class), eq(clock.instant().plus(delay))))
                .thenAnswer(invocation -> {
                    callbacks.add(invocation.getArgument(0));
                    return mock(ScheduledFuture.class);
                });
        var debouncer = new Debouncer(taskScheduler, delay);
        var calls = new ArrayList<String>();

        debouncer.call(() -> calls.add("first"));
        debouncer.call(() -> calls.add("second"));
        callbacks.getFirst().run();
        debouncer.call(() -> calls.add("latest"));
        callbacks.get(1).run();

        assertThat(calls).containsExactly("first");

        callbacks.get(2).run();
        assertThat(calls).containsExactly("first", "latest");

        debouncer.call(() -> calls.add("next burst"));
        debouncer.cancel();
        callbacks.get(3).run();

        assertThat(calls).containsExactly(
                "first",
                "latest",
                "next burst"
        );
    }

}
