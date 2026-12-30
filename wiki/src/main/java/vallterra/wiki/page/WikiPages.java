package vallterra.wiki.page;

import jakarta.annotation.Nullable;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;
import vallterra.bookkeeper.backend.image.WikiImageService;
import vallterra.bookkeeper.backend.image.WikiImageType;
import vallterra.bookkeeper.backend.user.WikiViewer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
@RequiredArgsConstructor
public class WikiPages {

    public static final String HOME = "/notes/vallterra/grendoor/eldoor/Guide.md";
    public static final String NAVIGATION_EVENTS = "/navigation/events";
    public static final String PRELOAD_HEADER = "X-Wiki-Preload";
    public static final String HX_REPLACE_URL = "HX-Replace-Url";
    public static final String HX_REDIRECT = "HX-Redirect";

    private final ResourcePatternResolver resourcePatternResolver;
    private final HttpServletRequest httpServletRequest;
    private final WikiImageService wikiImageService;

    private String stylesheet;
    private String script;
    private String symbols;

    @PostConstruct
    void locateBundles() throws IOException {
        stylesheet = findBundle("css/main.*.css").getContentAsString(StandardCharsets.UTF_8);
        script = "/assets/dist/" + findBundle("bundle.*.js").getFilename();
        symbols = "/assets/dist/" + findBundle("*.woff2").getFilename();
    }

    private Resource findBundle(String pattern) throws IOException {
        var resources = resourcePatternResolver.getResources("classpath*:wiki/assets/dist/" + pattern);
        if (resources.length != 1) {
            throw new IllegalStateException("Expected one wiki bundle for " + pattern);
        }

        return resources[0];
    }

    public ModelAndView page(WikiViewType view, WikiViewer viewer, @Nullable WikiContent content) {
        var fullPage = !Strings.CS.equals(httpServletRequest.getMethod(), "POST");
        var page = new ModelAndView("page")
                .addObject("fullPage", fullPage)
                .addObject("view", view)
                .addObject("viewer", viewer)
                .addObject("content", content)
                .addObject("links", content == null ? List.of() : content.links())
                .addObject("home", HOME)
                .addObject("stylesheet", stylesheet)
                .addObject("symbols", symbols)
                .addObject("script", script);

        if (fullPage || view == WikiViewType.PROFILE_UPDATE) {
            addAvatar(page, viewer);
        }

        return page;
    }

    public ModelAndView profileWidget(WikiViewer viewer) {
        var widget = new ModelAndView("profile-widget").addObject("viewer", viewer);
        addAvatar(widget, viewer);

        return widget;
    }

    private void addAvatar(ModelAndView page, WikiViewer viewer) {
        if (viewer.character() != null) {
            page.addObject("avatarUrl", portraitUrl(viewer.character().image()));
        }
    }

    @Nullable
    public String portraitUrl(@Nullable String filename) {
        var portrait = WikiImageType.PORTRAIT;
        if (StringUtils.isBlank(filename) || wikiImageService.find(portrait.getFolder(), filename).isEmpty()) {
            return null;
        }

        return portrait.url(filename);
    }

}
