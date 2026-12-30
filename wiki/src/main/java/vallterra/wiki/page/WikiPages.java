package vallterra.wiki.page;

import jakarta.annotation.Nullable;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.Strings;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;
import vallterra.bookkeeper.backend.user.WikiViewer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
@RequiredArgsConstructor
public class WikiPages {

    public static final String HOME = "/notes/vallterra/grendoor/eldoor/Guide.md";
    public static final String HX_REPLACE_URL = "HX-Replace-Url";
    public static final String HX_REDIRECT = "HX-Redirect";

    private final ResourcePatternResolver resourcePatternResolver;
    private final HttpServletRequest httpServletRequest;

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
        return new ModelAndView("page")
                .addObject("fullPage", !Strings.CS.equals(httpServletRequest.getMethod(), "POST"))
                .addObject("view", view)
                .addObject("viewer", viewer)
                .addObject("content", content)
                .addObject("links", content == null ? List.of() : content.links())
                .addObject("home", HOME)
                .addObject("stylesheet", stylesheet)
                .addObject("symbols", symbols)
                .addObject("script", script);
    }

}
