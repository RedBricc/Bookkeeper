package vallterra.wiki.notes;

import jakarta.annotation.Nullable;
import vallterra.wiki.page.WikiContent;
import vallterra.wiki.page.WikiLink;

import java.util.List;

public record WikiNote(
        String title,

        String html,

        @Nullable
        RegionType region,

        List<WikiLink> links,

        @Nullable
        String version
) implements WikiContent {
}
