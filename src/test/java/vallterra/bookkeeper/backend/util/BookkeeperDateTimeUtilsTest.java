package vallterra.bookkeeper.backend.util;

import org.jooq.types.YearToSecond;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class BookkeeperDateTimeUtilsTest {

    @ParameterizedTest
    @CsvSource({
            "1-0 2 0:05:00.0, 1Y 0M 2D 0h 5m 0s",
            "0-0 0 0:05:00.0, 5m 0s",
            "0-0 0 0:00:07.0, 7s",
            "0-0 0 0:00:00.0, ''"
    })
    void omitsLeadingZerosAndKeepsSmallerUnits(String interval, String expected) {
        assertThat(BookkeeperDateTimeUtils.formatDuration(YearToSecond.valueOf(interval))).isEqualTo(expected);
    }

    @Test
    void keepsTheSignForNegativeDurations() {
        var duration = YearToSecond.valueOf("0-0 0 0:05:00.0");

        assertThat(BookkeeperDateTimeUtils.formatDuration(duration.neg())).isEqualTo("-5m 0s");
    }

    @Test
    void preservesTheMissingDurationLabel() {
        assertThat(BookkeeperDateTimeUtils.formatDuration(null)).isEqualTo("0Y 0M 0D 0h 0m 0s");
    }

}
