package vallterra.wiki;

import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import vallterra.wiki.page.WikiPages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class WikiNoteApiTest extends AbstractWikiIntegrationTest {

    private static final String ELDOOR = "/notes/vallterra/grendoor/eldoor/Eldoor.md";
    private static final String GUILD = "/notes/vallterra/grendoor/eldoor/organizations/AshenlightGuild.md";

    private final MockMvc mockMvc;
    private final WikiFixtures wikiFixtures;

    @BeforeEach
    void guest() {
        var guest = wikiFixtures.account("Guest");
        wikiFixtures.character(guest, "Traveler");
        wikiFixtures.allow(
                "Guest",
                WikiPages.HOME,
                "view"
        );
    }

    @Test
    void servesTheGuideWithHashedAssetsAndACsrfProtectedFragment() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl(WikiPages.HOME));

        var session = new MockHttpSession();
        var page = mockMvc.perform(get(WikiPages.HOME).session(session))
                .andExpect(status().isOk())
                .andReturn();
        var html = Jsoup.parse(page.getResponse().getContentAsString());
        assertThat(html.select("#notes h1").text()).contains("Guide to Eldoor");
        assertThat(html.select("head style").html()).contains("@font-face");
        assertThat(html.select("link[rel=stylesheet]")).isEmpty();
        assertThat(html.select("body").attr("hx-headers")).contains("X-CSRF-TOKEN");
        assertThat(html.select("#profile-widget .username").text()).isEqualTo("Traveler");
        assertThat(html.select("a.unavailable").eachAttr("hx-post")).contains(ELDOOR);
        assertThat(html.select("#map img").attr("width")).isEqualTo("358");

        var script = html.select("script[src]").attr("src");
        assertThat(script).startsWith("/assets/dist/bundle.").endsWith(".js");
        var asset = mockMvc.perform(get(script)).andExpect(status().isOk()).andReturn();
        assertThat(asset.getResponse().getHeader("Cache-Control")).contains("public", "immutable");
        assertThat(asset.getRequest().getSession(false)).isNull();

        mockMvc.perform(post(WikiPages.HOME).session(session)).andExpect(status().isForbidden());

        var fragment = mockMvc.perform(wikiFixtures.withCsrf(session, post(WikiPages.HOME)))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(fragment.getResponse().getContentAsString())
                .contains("hx-swap-oob", "Guide to Eldoor")
                .doesNotContain(
                        "<html",
                        "<style>",
                        "@font-face"
                );
    }

    @Test
    void servesTheSameNoteAndAppliesTheSameAccessRulesWithATrailingSlash() throws Exception {
        var url = WikiPages.HOME + "/";
        var page = mockMvc.perform(get(url)).andExpect(status().isOk()).andReturn();
        assertThat(page.getResponse().getContentAsString()).contains("Guide to Eldoor");

        var session = new MockHttpSession();
        var fragment = mockMvc.perform(wikiFixtures.withCsrf(session, post(url))).andExpect(status().isOk()).andReturn();
        assertThat(fragment.getResponse().getContentAsString()).contains("Guide to Eldoor").doesNotContain("<html");

        var restricted = mockMvc.perform(get(GUILD + "/")).andExpect(status().isOk()).andReturn();
        assertThat(restricted.getResponse().getContentAsString()).contains("might know more").doesNotContain("eclectic");
    }

    @Test
    void filtersLinksAndNoteBodiesByRoleUsernameAndGuestOnEachRequest() throws Exception {
        var player = wikiFixtures.account("PlayerOne", "Archivist");
        wikiFixtures.character(player, "Aria");
        wikiFixtures.allow(
                "Archivist",
                "/notes/vallterra/grendoor/eldoor/*",
                "view"
        );
        wikiFixtures.allow(
                "PlayerOne",
                "/profile?*",
                "view"
        );

        var session = wikiFixtures.login(player);
        var page = mockMvc.perform(get(WikiPages.HOME).session(session)).andExpect(status().isOk()).andReturn();
        var html = Jsoup.parse(page.getResponse().getContentAsString());
        assertThat(html.select("#related-links a").eachAttr("href")).containsOnlyOnce(ELDOOR);

        var guild = mockMvc.perform(get(GUILD).session(session)).andExpect(status().isOk()).andReturn();
        assertThat(guild.getResponse().getContentAsString()).contains("/profile?character=Aria").doesNotContain("/profile?character=Traveler");

        var hidden = mockMvc.perform(get(GUILD)).andExpect(status().isOk()).andReturn();
        assertThat(hidden.getResponse().getContentAsString()).contains("Ashenlight Guild", "might know more").doesNotContain("Aria", "eclectic");
        wikiFixtures.allow(
                "Guest",
                GUILD,
                "view"
        );
        var visible = mockMvc.perform(get(GUILD)).andExpect(status().isOk()).andReturn();
        assertThat(visible.getResponse().getContentAsString()).contains("Aria", "eclectic").doesNotContain("might know more");

        mockMvc.perform(get("/wiki" + GUILD)).andExpect(status().isNotFound());
        mockMvc.perform(get("/homunculus")).andExpect(status().isNotFound());
    }

}
