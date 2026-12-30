package vallterra.wiki.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.Strings;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import vallterra.bookkeeper.backend.user.WikiUserService;
import vallterra.bookkeeper.backend.user.WikiViewer;
import vallterra.wiki.page.WikiPages;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class WikiSession {

    private static final String CHARACTER = "wikiCharacterId";
    private static final String EXPIRES_AT = "wikiExpiresAt";

    private final WikiUserService wikiUserService;
    private final HttpServletRequest httpServletRequest;
    private final HttpServletResponse httpServletResponse;
    private final ServerProperties serverProperties;
    private final Clock clock;

    public WikiViewer viewer() {
        var identity = identity();

        return wikiUserService.getViewer(identity.userId(), identity.characterId());
    }

    public WikiIdentity identity() {
        if (!(httpServletRequest.getUserPrincipal() instanceof Authentication authentication)
                || !(authentication.getPrincipal() instanceof WikiPrincipal principal)) {
            return WikiIdentity.GUEST;
        }

        var session = httpServletRequest.getSession(false);
        if (session == null) {
            return WikiIdentity.GUEST;
        }

        var now = clock.instant();
        if (!(session.getAttribute(EXPIRES_AT) instanceof Instant expiresAt) || !now.isBefore(expiresAt)) {
            session.invalidate();

            return WikiIdentity.GUEST;
        }

        if (isUserActivity() && httpServletRequest.getAttribute(EXPIRES_AT) == null) {
            renew(session, now);
        }

        return new WikiIdentity(principal.getWikiUserId(), (Integer) session.getAttribute(CHARACTER));
    }

    private boolean isUserActivity() {
        // An idle tab reconnects to the event stream and preloads notes without a visit.
        return !Strings.CS.equals(httpServletRequest.getRequestURI(), WikiPages.NAVIGATION_EVENTS)
                && !Strings.CS.equals(httpServletRequest.getHeader(WikiPages.PRELOAD_HEADER), "1");
    }

    private void renew(HttpSession session, Instant now) {
        var cookie = serverProperties.getServlet().getSession().getCookie();
        var expiresAt = now.plus(cookie.getMaxAge());
        session.setAttribute(EXPIRES_AT, expiresAt);
        httpServletRequest.setAttribute(EXPIRES_AT, expiresAt);

        var refreshed = ResponseCookie.from(cookie.getName(), session.getId())
                .path("/")
                .maxAge(cookie.getMaxAge())
                .httpOnly(true)
                .secure(httpServletRequest.isSecure() || Boolean.TRUE.equals(cookie.getSecure()))
                .sameSite(cookie.getSameSite().attributeValue())
                .build();
        httpServletResponse.addHeader(HttpHeaders.SET_COOKIE, refreshed.toString());
    }

    public Duration cacheLifetime() {
        var limit = Duration.ofMinutes(10);
        var session = httpServletRequest.getSession(false);
        if (session != null && session.getAttribute(EXPIRES_AT) instanceof Instant expiresAt) {
            var remaining = Duration.between(clock.instant(), expiresAt);
            if (remaining.compareTo(limit) < 0) {
                return remaining;
            }
        }

        return limit;
    }

    public void loggedIn(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        var lifetime = serverProperties.getServlet().getSession().getCookie().getMaxAge();
        var session = request.getSession();
        session.setMaxInactiveInterval(Math.toIntExact(lifetime.toSeconds()));
        session.setAttribute(EXPIRES_AT, clock.instant().plus(lifetime));
        session.removeAttribute(CHARACTER);

        var principal = (WikiPrincipal) authentication.getPrincipal();
        var viewer = wikiUserService.getViewer(principal.getWikiUserId(), null);
        response.setHeader(WikiPages.HX_REDIRECT, viewer.needsSelection() ? "/select-character" : WikiPages.HOME);
    }

    public void selectCharacter(Integer characterId) {
        var selected = wikiUserService.selectCharacter(viewer(), characterId);
        httpServletRequest.getSession().setAttribute(CHARACTER, selected.id());
    }

}
