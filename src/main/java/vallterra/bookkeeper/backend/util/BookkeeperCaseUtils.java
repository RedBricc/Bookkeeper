package vallterra.bookkeeper.backend.util;

import jakarta.annotation.Nullable;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.Strings;
import org.apache.commons.text.WordUtils;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BookkeeperCaseUtils {

    public static String snakeCaseToTitleCase(@Nullable String input) {
        var spaceSeparated = Strings.CS.replace(
                input,
                "_",
                " "
        );

        return WordUtils.capitalizeFully(spaceSeparated);
    }

}
