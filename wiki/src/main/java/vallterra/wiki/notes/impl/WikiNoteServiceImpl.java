package vallterra.wiki.notes.impl;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.jsoup.nodes.Document;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriUtils;
import vallterra.bookkeeper.backend.user.CharacterRepository;
import vallterra.bookkeeper.backend.user.WikiPermissionRepository;
import vallterra.bookkeeper.backend.user.WikiPermissions;
import vallterra.bookkeeper.backend.user.WikiUserService;
import vallterra.wiki.notes.RegionType;
import vallterra.wiki.notes.WikiMarkdown;
import vallterra.wiki.notes.WikiNavigation;
import vallterra.wiki.notes.WikiNote;
import vallterra.wiki.notes.WikiNoteService;
import vallterra.wiki.page.WikiLink;
import vallterra.wiki.security.WikiIdentity;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WikiNoteServiceImpl implements WikiNoteService {

    private final WikiUserService wikiUserService;
    private final WikiMarkdown wikiMarkdown;
    private final ResourcePatternResolver resourcePatternResolver;
    private final WikiPermissionRepository wikiPermissionRepository;
    private final CharacterRepository characterRepository;

    private final Map<String, Document> notes = new HashMap<>();

    @PostConstruct
    void loadNotes() throws IOException {
        for (var resource : resourcePatternResolver.getResources("classpath*:wiki/notes/**/*.md")) {
            var name = StringUtils.substringAfterLast(resource.getURL().toExternalForm(), "/wiki/notes/");
            var path = "/notes/" + UriUtils.decode(name, StandardCharsets.UTF_8);
            var markdown = resource.getContentAsString(StandardCharsets.UTF_8);
            notes.put(path, wikiMarkdown.parse(markdown, path));
        }
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "wikiNavigation", sync = true, condition = "@wikiNavigationCache.enabled")
    public WikiNavigation navigation(WikiIdentity identity) {
        var viewer = wikiUserService.getViewer(identity.userId(), identity.characterId());
        var permissions = wikiPermissionRepository.findBySubjects(viewer.account().subjects());

        return new WikiNavigation(viewer, permissions);
    }

    @Override
    public WikiNote read(WikiNavigation navigation, String path) {
        var source = notes.get(path);
        var permissions = navigation.getPermissions();
        if (source == null || !permissions.canView(path)) {
            return new WikiNote(
                    title(path),
                    "",
                    null,
                    List.of(),
                    null
            );
        }

        // Never admit arbitrary request paths or denied pages into the cache.
        return navigation.note(path, url -> render(source, permissions, url));
    }

    private WikiNote render(Document source, WikiPermissions permissions, String path) {
        var document = source.clone();
        if (Strings.CS.equals(path, WikiNavigation.GUILD)) {
            appendMembers(document);
        }

        var links = markAvailableLinks(document, permissions);

        return new WikiNote(
                title(path),
                document.body().html(),
                RegionType.forPath(path),
                links,
                UUID.randomUUID().toString()
        );
    }

    private void appendMembers(Document document) {
        var list = document.body().appendElement("ul");
        for (var member : characterRepository.findGuildMembers()) {
            if (StringUtils.isBlank(member.slug())) {
                continue;
            }

            var url = WikiLink.profile(member.slug(), member.name()).url();
            var anchor = list.appendElement("li").appendElement("a").text(member.name());
            wikiMarkdown.enableNavigation(anchor, url);
        }
    }

    private List<WikiLink> markAvailableLinks(Document document, WikiPermissions permissions) {
        var links = new LinkedHashMap<String, WikiLink>();
        for (var anchor : document.select("a[hx-post]")) {
            var url = anchor.attr("href");
            var isAvailable = permissions.canView(url);
            anchor.addClass(isAvailable ? "available" : "unavailable");
            if (!isAvailable) {
                continue;
            }

            var label = Strings.CS.startsWith(url, "/notes/") ? title(url) : anchor.text();
            links.putIfAbsent(url, new WikiLink(url, label));
        }

        return List.copyOf(links.values());
    }

    private String title(String path) {
        var filename = StringUtils.substringAfterLast(path, "/");
        var stem = StringUtils.substringBefore(filename, ".");

        return StringUtils.join(StringUtils.splitByCharacterTypeCamelCase(stem), ' ');
    }

}
