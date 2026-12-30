package vallterra.wiki.notes;

import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.commonmark.Extension;
import org.commonmark.ext.autolink.AutolinkExtension;
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.ext.heading.anchor.HeadingAnchorExtension;
import org.commonmark.ext.task.list.items.TaskListItemsExtension;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriUtils;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Component
public class WikiMarkdown {

    private static final List<Extension> EXTENSIONS = List.of(
            AutolinkExtension.create(),
            StrikethroughExtension.create(),
            TablesExtension.create(),
            HeadingAnchorExtension.create(),
            TaskListItemsExtension.create()
    );

    private final Parser parser = Parser.builder().extensions(EXTENSIONS).build();
    private final HtmlRenderer renderer = HtmlRenderer.builder()
            .extensions(EXTENSIONS)
            .softbreak("<br>\n")
            .escapeHtml(true)
            .sanitizeUrls(true)
            .percentEncodeUrls(true)
            .build();

    public String render(@Nullable String markdown, String path) {
        return parse(markdown, path).body().html();
    }

    public Document parse(@Nullable String markdown, String path) {
        var document = Jsoup.parseBodyFragment(renderer.render(parser.parse(StringUtils.defaultString(markdown))));
        document.outputSettings().prettyPrint(false);

        var base = URI.create(UriUtils.encodePath(path, StandardCharsets.UTF_8));
        for (var anchor : document.select("a[href]")) {
            prepareLink(anchor, base);
        }

        return document;
    }

    private void prepareLink(Element anchor, URI base) {
        var href = anchor.attr("href");
        if (StringUtils.isBlank(href) || Strings.CS.contains(href, "#")) {
            return;
        }

        try {
            var target = base.resolve(href);
            if (!target.isAbsolute()
                    && target.getAuthority() == null
                    && Strings.CS.startsWith(target.getRawPath(), "/notes/")) {
                enableNavigation(anchor, target.toString());
            }
        } catch (IllegalArgumentException error) {
            log.warn(
                    "Invalid Markdown link on {}",
                    base,
                    error
            );
            anchor.removeAttr("href");
        }
    }

    public void enableNavigation(Element anchor, String url) {
        anchor.attr("href", url)
                .attr("hx-post", url)
                .attr("hx-push-url", "true")
                .attr("hx-swap", "outerHTML show:window:top")
                .attr("hx-target", "#notes");
    }

}
