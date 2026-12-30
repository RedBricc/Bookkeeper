package vallterra.wiki.notes;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.Strings;

@Getter
@RequiredArgsConstructor
public enum RegionType {

    ELDOOR(
            "eldoor",
            358,
            264
    ),
    GRENDOOR(
            "grendoor",
            260,
            375
    ),
    AVALLACH(
            "avallach",
            261,
            383
    ),
    VALLTERRA(
            "vallterra",
            262,
            384
    );

    private final String file;
    private final int width;
    private final int height;

    public static RegionType forPath(String path) {
        for (var region : values()) {
            if (Strings.CS.contains(path, "/" + region.file + "/")) {
                return region;
            }
        }

        return VALLTERRA;
    }

}
