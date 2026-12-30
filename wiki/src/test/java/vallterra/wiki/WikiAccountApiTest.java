package vallterra.wiki;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jooq.generated.tables.pojos.BookkeeperUser;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import vallterra.bookkeeper.backend.user.BookkeeperUserRepository;
import vallterra.bookkeeper.backend.user.VallterraUserRepository;
import vallterra.wiki.page.WikiPages;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class WikiAccountApiTest extends AbstractWikiIntegrationTest {

    private static final Instant LOGIN_TIME = Instant.parse("2026-03-08T10:00:00Z");

    private final MockMvc mockMvc;
    private final TestRestTemplate testRestTemplate;
    private final WikiFixtures wikiFixtures;
    private final BookkeeperUserRepository bookkeeperUserRepository;
    private final VallterraUserRepository vallterraUserRepository;
    private final PasswordEncoder passwordEncoder;

    @MockitoBean
    private Clock clock;

    @BeforeEach
    void initialTime() {
        when(clock.instant()).thenReturn(LOGIN_TIME);
    }

    @Test
    void sendsTheSessionCookieBeforeStreamingTheStylesheet() {
        var login = testRestTemplate.getForEntity("/login/", String.class);
        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
        var cookie = login.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertThat(cookie).startsWith("WIKI_SESSION=");
        assertThat(login.getBody()).contains("</html>");

        var form = Jsoup.parse(login.getBody()).select("#login form");
        var token = form.select("input[name=_csrf]").val();
        assertThat(token).isNotBlank();

        var headers = new HttpHeaders();
        headers.set(HttpHeaders.COOKIE, StringUtils.substringBefore(cookie, ";"));
        headers.set("X-CSRF-TOKEN", token);
        var nextPage = testRestTemplate.postForEntity(
                "/",
                new HttpEntity<>(headers),
                String.class
        );
        assertThat(nextPage.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(nextPage.getHeaders().getFirst(WikiPages.HX_REPLACE_URL)).isEqualTo(WikiPages.HOME);
    }

    @Test
    void rejectsManagementCredentialsAndIncorrectWikiPasswords() throws Exception {
        bookkeeperUserRepository.save(new BookkeeperUser()
                .setUsername("Manager")
                .setPassword(passwordEncoder.encode(WikiFixtures.PASSWORD)));

        var manager = post("/login").param("username", "Manager").param("password", WikiFixtures.PASSWORD);
        mockMvc.perform(wikiFixtures.withCsrf(new MockHttpSession(), manager)).andExpect(status().isUnauthorized());

        var wikiUser = wikiFixtures.account("WikiPlayer");
        var wrong = post("/login/").param("username", wikiUser.getUsername()).param("password", "Wrong");
        mockMvc.perform(wikiFixtures.withCsrf(new MockHttpSession(), wrong)).andExpect(status().isUnauthorized());

        mockMvc.perform(get("/settings")).andExpect(status().isForbidden());
        mockMvc.perform(get("/quests")).andExpect(status().isNotFound());
    }

    @Test
    void keepsGuestCharactersOutOfTheSignedInSelectionFlow() throws Exception {
        var guest = wikiFixtures.account("Guest");
        var traveler = wikiFixtures.character(guest, "Traveler");
        var select = post("/profile/select-character").param("characterId", traveler.getId().toString());

        mockMvc.perform(wikiFixtures.withCsrf(new MockHttpSession(), select)).andExpect(status().isForbidden());
    }

    @Test
    void offersOnlyOwnedCharactersAndProtectsSelectionAndLogout() throws Exception {
        var user = wikiFixtures.account("PlayerOne", "player");
        var first = wikiFixtures.character(user, "Aria");
        var second = wikiFixtures.character(user, "Jorin");
        var other = wikiFixtures.character(wikiFixtures.account("PlayerTwo"), "Bryn");
        var session = wikiFixtures.login(user, "/select-character");

        var page = mockMvc.perform(get("/select-character").session(session)).andExpect(status().isOk()).andReturn();
        var choices = Jsoup.parse(page.getResponse().getContentAsString()).select("#characterId option");
        assertThat(choices.eachText()).containsExactly(first.getName(), second.getName());

        var wrong = post("/profile/select-character").param("characterId", other.getId().toString());
        mockMvc.perform(wikiFixtures.withCsrf(session, wrong)).andExpect(status().isForbidden());

        var select = post("/profile/select-character").param("characterId", second.getId().toString());
        mockMvc.perform(wikiFixtures.withCsrf(session, select))
                .andExpect(status().isOk())
                .andExpect(header().string("HX-Redirect", WikiPages.HOME));

        var profile = mockMvc.perform(get("/profile-widget").session(session)).andExpect(status().isOk()).andReturn();
        assertThat(profile.getResponse().getContentAsString()).contains("Jorin").doesNotContain("Bryn");

        mockMvc.perform(post("/logout").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(wikiFixtures.withCsrf(session, post("/logout")))
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge("WIKI_SESSION", 0))
                .andExpect(header().string("HX-Redirect", "/login"));
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void rechecksPoliciesAndLimitsLargeTextWhileUpdatingSharedPreferences() throws Exception {
        var user = wikiFixtures.account("Writer");
        wikiFixtures.character(user, "Aria");
        var preferences = vallterraUserRepository.getById(user.getVallterraUserId());
        vallterraUserRepository.save(preferences.setAllowLarge(false).setPrefersLarge(false));
        wikiFixtures.allow(
                "Writer",
                "/settings",
                "view"
        );

        var session = wikiFixtures.login(user);
        var settings = mockMvc.perform(get("/settings").session(session)).andExpect(status().isOk()).andReturn();
        assertThat(settings.getResponse().getContentAsString()).contains("Dark Mode").doesNotContain("Old Man Mode");

        mockMvc.perform(wikiFixtures.withCsrf(session, post("/settings/update"))).andExpect(status().isForbidden());

        wikiFixtures.allow(
                "Writer",
                "/settings/update",
                "edit"
        );
        var request = post("/settings/update").param("prefersLarge", "on");
        var response = mockMvc.perform(wikiFixtures.withCsrf(session, request)).andExpect(status().isOk()).andReturn();
        assertThat(response.getResponse().getContentAsString()).contains("'dark', false", "'large', false");

        var updated = vallterraUserRepository.getById(user.getVallterraUserId());
        assertThat(updated.getPrefersDark()).isFalse();
        assertThat(updated.getPrefersLarge()).isFalse();
    }

    @Test
    void extendsLoginForThirtyDaysFromTheLastVisit() throws Exception {
        var user = wikiFixtures.account("Reader", "player");
        wikiFixtures.character(user, "Aria");
        var session = wikiFixtures.login(user);
        var lifetime = Duration.ofDays(30);
        assertThat(session.getMaxInactiveInterval()).isEqualTo(lifetime.toSeconds());

        when(clock.instant()).thenReturn(LOGIN_TIME.plus(Duration.ofDays(29)));
        var visit = mockMvc.perform(get(WikiPages.HOME).session(session).secure(true))
                .andExpect(status().isOk())
                .andExpect(cookie().value("WIKI_SESSION", session.getId()))
                .andExpect(cookie().maxAge("WIKI_SESSION", Math.toIntExact(lifetime.toSeconds())))
                .andExpect(cookie().httpOnly("WIKI_SESSION", true))
                .andExpect(cookie().secure("WIKI_SESSION", true))
                .andExpect(cookie().path("WIKI_SESSION", "/"))
                .andReturn();
        assertThat(visit.getResponse().getHeaders(HttpHeaders.SET_COOKIE)).singleElement().asString().contains("SameSite=Strict");

        when(clock.instant()).thenReturn(LOGIN_TIME.plus(Duration.ofDays(58)));
        var profile = mockMvc.perform(get("/profile-widget").session(session)).andExpect(status().isOk()).andReturn();
        assertThat(profile.getResponse().getContentAsString()).contains("Aria");
    }

    @Test
    void expiresAfterThirtyDaysEvenWhenBackgroundNavigationContinues() throws Exception {
        var user = wikiFixtures.account("PlayerOne", "player");
        wikiFixtures.character(user, "Aria");
        var session = wikiFixtures.login(user);
        var preload = wikiFixtures.withCsrf(session, post(WikiPages.HOME).header("X-Wiki-Preload", "1"));

        when(clock.instant()).thenReturn(LOGIN_TIME.plus(Duration.ofDays(29)));
        mockMvc.perform(preload).andExpect(status().isOk()).andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
        mockMvc.perform(get("/navigation/events").session(session))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));

        when(clock.instant()).thenReturn(LOGIN_TIME.plus(Duration.ofDays(30)));
        var page = mockMvc.perform(get(WikiPages.HOME).session(session)).andExpect(status().isOk()).andReturn();
        var html = Jsoup.parse(page.getResponse().getContentAsString());
        assertThat(html.select("#profile-widget .username").text()).isEqualTo("Traveler");
        assertThat(html.text()).doesNotContain("Aria");
        assertThat(session.isInvalid()).isTrue();

        var guestSession = (MockHttpSession) page.getRequest().getSession(false);
        assertNotNull(guestSession);

        var headers = html.select("body").attr("hx-headers");
        var token = (CsrfToken) page.getRequest().getAttribute(CsrfToken.class.getName());
        assertNotNull(token);
        assertThat(headers).contains(token.getToken());
        mockMvc.perform(post(WikiPages.HOME).session(guestSession).header(token.getHeaderName(), token.getToken()))
                .andExpect(status().isOk());
    }

}
