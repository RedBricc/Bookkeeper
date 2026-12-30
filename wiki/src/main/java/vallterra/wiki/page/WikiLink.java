package vallterra.wiki.page;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

public record WikiLink(
        String url,
        String title
) {

    public static WikiLink profile(String slug, String name) {
        return new WikiLink("/profile?character=" + UriUtils.encode(slug, StandardCharsets.UTF_8), name);
    }

    public static String localPath(String path) {
        return "/" + StringUtils.stripStart(path, "/\\");
    }

}
