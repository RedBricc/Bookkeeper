package vallterra.bookkeeper.backend.util;

import jakarta.annotation.Nullable;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.jooq.types.YearToSecond;

import java.time.Duration;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BookkeeperDateTimeUtils {

    // The wiki expresses elapsed game time in the largest exact unit.
    public static String formatRewardDuration(@Nullable YearToSecond interval) {
        if (interval == null || interval.getSign() < 0 || interval.getNano() != 0) {
            return "";
        }

        var days = interval.getYears() * 365L + interval.getMonths() * 30L + interval.getDays();
        var seconds = Duration.ofDays(days)
                .plusHours(interval.getHours())
                .plusMinutes(interval.getMinutes())
                .plusSeconds(interval.getSeconds())
                .getSeconds();
        for (var unit : RewardUnitType.values()) {
            if (seconds >= unit.seconds && seconds % unit.seconds == 0) {
                var count = seconds / unit.seconds;

                return count + " " + unit.label + (count == 1 ? "" : "s");
            }
        }

        return "";
    }

    @RequiredArgsConstructor
    private enum RewardUnitType {

        YEAR(365 * 86400, "year"),
        MONTH(30 * 86400, "month"),
        WEEK(7 * 86400, "week"),
        DAY(86400, "day"),
        HOUR(3600, "hour"),
        MINUTE(60, "minute"),
        SECOND(1, "second");

        private final long seconds;
        private final String label;
    }

    public static String formatDuration(@Nullable YearToSecond duration) {
        if (duration == null) {
            return "0Y 0M 0D 0h 0m 0s";
        }

        var parts = new int[] {
                duration.getYears(),
                duration.getMonths(),
                duration.getDays(),
                duration.getHours(),
                duration.getMinutes(),
                duration.getSeconds()
        };
        var units = "YMDhms";
        var result = new StringBuilder();
        for (var index = 0; index < parts.length; index++) {
            if (result.isEmpty() && parts[index] == 0) {
                continue;
            }

            if (!result.isEmpty()) {
                result.append(' ');
            }

            result.append(parts[index]).append(units.charAt(index));
        }

        return duration.getSign() < 0 ? "-" + result : result.toString();
    }

}
