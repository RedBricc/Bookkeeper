package vallterra.wiki.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import vallterra.bookkeeper.backend.user.WikiUserService;
import vallterra.bookkeeper.backend.user.WikiViewer;
import vallterra.wiki.page.WikiPages;

import java.time.Clock;

@Component
@RequiredArgsConstructor
public class WikiSession {

    private static final String CHARACTER = "wikiCharacterId";

    private final WikiUserService wikiUserService;
    private final HttpServletRequest httpServletRequest;
    private final Clock clock;

    public WikiViewer viewer() {
        if (!(httpServletRequest.getUserPrincipal() instanceof Authentication authentication)
                || !(authentication.getPrincipal() instanceof WikiPrincipal principal)) {
            return wikiUserService.getViewer(null, null);
        }

        var session = httpServletRequest.getSession();
        if (!clock.instant().isBefore(principal.getExpiresAt())) {
            session.invalidate();

            return wikiUserService.getViewer(null, null);
        }

        return wikiUserService.getViewer(principal.getWikiUserId(), (Integer) session.getAttribute(CHARACTER));
    }

    public void loggedIn(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        request.getSession().removeAttribute(CHARACTER);
        var principal = (WikiPrincipal) authentication.getPrincipal();
        var viewer = wikiUserService.getViewer(principal.getWikiUserId(), null);
        response.setHeader(WikiPages.HX_REDIRECT, viewer.needsSelection() ? "/select-character" : WikiPages.HOME);
    }

    public void selectCharacter(Integer characterId) {
        var selected = wikiUserService.selectCharacter(viewer(), characterId);
        httpServletRequest.getSession().setAttribute(CHARACTER, selected.id());
    }

}
