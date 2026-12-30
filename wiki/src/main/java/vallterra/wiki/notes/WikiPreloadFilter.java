package vallterra.wiki.notes;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.Strings;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import vallterra.wiki.page.WikiPages;
import vallterra.wiki.security.WikiSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class WikiPreloadFilter extends OncePerRequestFilter {

    private static final int MAX_PER_USER = 20;
    private static final int MAX_TOTAL = 200;

    private final WikiSession wikiSession;
    private final Map<String, Integer> active = new HashMap<>();
    private int total;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !Strings.CS.equals(request.getHeader(WikiPages.PRELOAD_HEADER), "1")
                || !Strings.CS.equals(request.getMethod(), "POST")
                || !Strings.CS.startsWith(request.getRequestURI(), "/notes/");
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        var userId = wikiSession.identity().userId();
        var key = userId == null ? "guest:" + request.getSession().getId() : "user:" + userId;
        if (!acquire(key)) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());

            return;
        }

        try {
            chain.doFilter(request, response);
        } finally {
            release(key);
        }
    }

    private synchronized boolean acquire(String key) {
        var count = active.getOrDefault(key, 0);
        if (total >= MAX_TOTAL || count >= MAX_PER_USER) {
            return false;
        }

        active.put(key, count + 1);
        total++;

        return true;
    }

    private synchronized void release(String key) {
        active.computeIfPresent(key, (_, count) -> count == 1 ? null : count - 1);
        total--;
    }

}
