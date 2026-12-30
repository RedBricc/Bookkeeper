package vallterra.bookkeeper.backend.util;

import jakarta.annotation.Nullable;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jooq.types.YearToSecond;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BookkeeperDateTimeUtils {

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
