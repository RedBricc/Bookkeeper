package vallterra.wiki;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import vallterra.wiki.notes.WikiPreloadFilter;
import vallterra.wiki.page.WikiPages;
import vallterra.wiki.security.WikiIdentity;
import vallterra.wiki.security.WikiSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WikiPreloadFilterTest {

    private final WikiSession wikiSession = mock(WikiSession.class);
    private final WikiPreloadFilter wikiPreloadFilter = new WikiPreloadFilter(wikiSession);

    @Test
    void enforcesTheAccountLimitAcrossSessionsAndLeavesNavigationAvailable() throws Exception {
        when(wikiSession.identity()).thenReturn(new WikiIdentity(12, 5));

        assertAtCapacity(1);
    }

    @Test
    void admitsTenGuestSessionsAndReleasesCapacityAfterCompletion() throws Exception {
        when(wikiSession.identity()).thenReturn(WikiIdentity.GUEST);

        assertAtCapacity(10);
        assertThat(request(new MockHttpSession(), true)).isEqualTo(200);
    }

    private void assertAtCapacity(int users) throws Exception {
        var started = new CountDownLatch(20 * users);
        var release = new CountDownLatch(1);
        FilterChain hold = (_, _) -> {
            started.countDown();
            try {
                release.await();
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new ServletException(error);
            }
        };

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var results = new ArrayList<Future<Integer>>();
            for (var user = 0; user < users; user++) {
                var session = new MockHttpSession();
                for (var i = 0; i < 20; i++) {
                    results.add(executor.submit(() -> execute(preload(session), hold)));
                }
            }

            try {
                assertThat(started.await(5, TimeUnit.SECONDS)).isTrue();
                assertThat(request(new MockHttpSession(), true)).isEqualTo(429);
                assertThat(request(new MockHttpSession(), false)).isEqualTo(200);
            } finally {
                release.countDown();
            }

            for (var result : results) {
                assertThat(result.get()).isEqualTo(200);
            }
        }
    }

    private int request(MockHttpSession session, boolean isPreload) throws ServletException, IOException {
        var request = preload(session);
        if (!isPreload) {
            request.removeHeader("X-Wiki-Preload");
        }

        return execute(request, (_, _) -> {});
    }

    private MockHttpServletRequest preload(MockHttpSession session) {
        var request = new MockHttpServletRequest("POST", WikiPages.HOME);
        request.setSession(session);
        request.addHeader("X-Wiki-Preload", "1");

        return request;
    }

    private int execute(MockHttpServletRequest request, FilterChain chain) throws ServletException, IOException {
        var response = new MockHttpServletResponse();
        wikiPreloadFilter.doFilter(
                request,
                response,
                chain
        );

        return response.getStatus();
    }

}
