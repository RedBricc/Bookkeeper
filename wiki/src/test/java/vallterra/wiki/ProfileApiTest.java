package vallterra.wiki;

import lombok.RequiredArgsConstructor;
import org.jooq.generated.tables.pojos.Character;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import vallterra.bookkeeper.backend.user.CharacterRepository;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ProfileApiTest extends AbstractWikiIntegrationTest {

    private final MockMvc mockMvc;
    private final WikiFixtures wikiFixtures;
    private final CharacterRepository characterRepository;

    private Character hero;
    private Character stranger;
    private MockHttpSession session;

    @BeforeEach
    void signIn() throws Exception {
        var user = wikiFixtures.account("PlayerOne", "player");
        hero = wikiFixtures.character(user, "Aria");
        stranger = wikiFixtures.character(wikiFixtures.account("PlayerTwo"), "Bryn");
        session = wikiFixtures.login(user);
    }

    @Test
    void showsTheOwnerEditControlsAndKeepsNotesPrivate() throws Exception {
        var profile = mockMvc.perform(get("/profile").session(session)).andExpect(status().isOk()).andReturn();
        assertThat(profile.getResponse().getContentAsString()).contains("Aria", "/profile/edit?character=Aria");

        var editor = mockMvc.perform(get("/profile/edit").session(session)).andExpect(status().isOk()).andReturn();
        var form = Jsoup.parse(editor.getResponse().getContentAsString()).select("form#profile-edit");
        assertThat(form.attr("enctype")).isEqualTo("multipart/form-data");
        assertThat(form.attr("hx-target")).isEqualTo("this");

        var publicPage = mockMvc.perform(get("/profile?character=Bryn").session(session))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(publicPage.getResponse().getContentAsString()).contains("Bryn").doesNotContain("/profile/edit", stranger.getNotes());

        mockMvc.perform(get("/profile/edit?character=Bryn").session(session)).andExpect(status().isForbidden());

        var notes = mockMvc.perform(get("/user-notes?character=Bryn").session(session)).andExpect(status().isOk()).andReturn();
        assertThat(notes.getResponse().getContentAsString()).contains("Nice try").doesNotContain(stranger.getNotes(), "/user-notes/update");
    }

    @Test
    void usesTravelerForAMissingPortraitWithoutChangingTheStoredFilename() throws Exception {
        var missing = "Aria-" + "0".repeat(64) + ".webp";
        characterRepository.save(hero.setImage(missing));

        for (var url : List.of("/profile", "/profile/edit")) {
            var result = mockMvc.perform(get(url).session(session)).andExpect(status().isOk()).andReturn();
            var html = Jsoup.parse(result.getResponse().getContentAsString());
            assertThat(html.select(".profile-avatar").attr("src")).isEqualTo("/assets/static/profile_full_v2.webp");
            assertThat(html.select("#profile-widget .avatar.full").attr("src")).isEqualTo("/assets/static/profile_small.webp");
            assertThat(html.select("img[src*='" + missing + "']")).isEmpty();
        }

        var widget = mockMvc.perform(get("/profile-widget").session(session)).andExpect(status().isOk()).andReturn();
        var avatar = Jsoup.parse(widget.getResponse().getContentAsString()).select(".avatar.full");
        assertThat(avatar.attr("src")).isEqualTo("/assets/static/profile_small.webp");
        assertThat(characterRepository.getById(hero.getId()).getImage()).isEqualTo(missing);

        mockMvc.perform(get("/assets/uploaded/profile_image/" + missing)).andExpect(status().isNotFound());
        mockMvc.perform(get("/assets/static/profile_full_v2.webp")).andExpect(status().isOk());
        mockMvc.perform(get("/assets/static/profile_small.webp")).andExpect(status().isOk());
    }

    @Test
    void storesTheActualImageAndOnlyTheEditableProfileFields() throws Exception {
        var bytes = new ClassPathResource("wiki/assets/static/logo_64.webp").getContentAsByteArray();
        var image = new MockMultipartFile(
                "image",
                "old-name.jpg",
                "image/jpeg",
                bytes
        );
        var request = multipart("/profile/update?character=Aria")
                .file(image)
                .param("id", hero.getId().toString())
                .param("name", "Aria the Bold")
                .param("shortName", "Ari")
                .param("class", "Wizard")
                .param("level", "3")
                .param("race", "")
                .param("points", "9000")
                .param("characterNotes", "Should not change")
                .param("wikiUserId", stranger.getWikiUserId().toString())
                .param("bio", "<script>unsafe()</script>");

        var response = mockMvc.perform(wikiFixtures.withCsrf(session, request)).andExpect(status().isOk()).andReturn();
        var html = Jsoup.parse(response.getResponse().getContentAsString());
        assertThat(html.select("#profile h1").text()).isEqualTo("Aria the Bold");
        assertThat(html.select("#profile-widget .username").text()).isEqualTo("Ari");
        assertThat(html.select("#profile script")).isEmpty();

        var saved = characterRepository.getById(hero.getId());
        assertThat(saved.getMainClass()).isEqualTo("Wizard");
        assertThat(saved.getLevel()).isEqualTo(3);
        assertThat(saved.getRace()).isEqualTo(hero.getRace());
        assertThat(saved.getPoints()).isEqualTo(hero.getPoints());
        assertThat(saved.getWikiUserId()).isEqualTo(hero.getWikiUserId());
        assertThat(saved.getNotes()).isEqualTo(hero.getNotes());
        assertThat(saved.getImage()).matches("Aria-[0-9a-f]{64}[.]webp");

        var portraitUrl = "/assets/uploaded/profile_image/" + saved.getImage();
        assertThat(html.select(".profile-avatar").attr("src")).isEqualTo(portraitUrl);
        assertThat(html.select("#profile-widget .avatar").attr("src")).isEqualTo(portraitUrl);
        assertThat(html.select("#profile-widget .avatar.full")).isEmpty();

        var portrait = mockMvc.perform(get(portraitUrl))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(portrait.getResponse().getContentType()).isEqualTo("image/webp");
        assertThat(portrait.getResponse().getContentAsByteArray()).isEqualTo(bytes);

        var other = mockMvc.perform(get("/profile?character=Bryn").session(session)).andExpect(status().isOk()).andReturn();
        var otherProfile = Jsoup.parse(other.getResponse().getContentAsString());
        assertThat(otherProfile.select(".profile-avatar").attr("src")).isEqualTo("/assets/static/profile_full_v2.webp");
        assertThat(otherProfile.select("#profile-widget .avatar").attr("src")).isEqualTo(portraitUrl);
    }

    @Test
    void rejectsNonImageDataBeforeSavingTheProfile() throws Exception {
        var fake = new MockMultipartFile(
                "image",
                "portrait.png",
                "image/png",
                "<html>no</html>".getBytes(StandardCharsets.UTF_8)
        );
        var request = multipart("/profile/update?character=Aria")
                .file(fake)
                .param("id", hero.getId().toString())
                .param("name", "Unsaved");
        mockMvc.perform(wikiFixtures.withCsrf(session, request)).andExpect(status().isBadRequest());

        assertThat(characterRepository.getById(hero.getId()).getName()).isEqualTo(hero.getName());
    }

    @Test
    void validatesBothTheFormIdAndTheRequestedCharacter() throws Exception {
        var missingId = post("/profile/update?character=Aria").param("name", "New character");
        mockMvc.perform(wikiFixtures.withCsrf(session, missingId)).andExpect(status().isBadRequest());

        var wrongId = post("/profile/update?character=Aria")
                .param("id", stranger.getId().toString())
                .param("name", "Wrong");
        mockMvc.perform(wikiFixtures.withCsrf(session, wrongId)).andExpect(status().isForbidden());

        var wrongSlug = post("/user-notes/update?character=Bryn")
                .param("id", hero.getId().toString())
                .param("characterNotes", "Wrong");
        mockMvc.perform(wikiFixtures.withCsrf(session, wrongSlug)).andExpect(status().isForbidden());

        var update = post("/user-notes/update?character=Aria")
                .param("id", hero.getId().toString())
                .param("characterNotes", "Find the tower")
                .param("name", "Should not change");
        var result = mockMvc.perform(wikiFixtures.withCsrf(session, update)).andExpect(status().isOk()).andReturn();
        assertThat(result.getResponse().getContentAsString()).contains("user-notes-result", "Updated!");

        var saved = characterRepository.getById(hero.getId());
        assertThat(saved.getNotes()).isEqualTo("Find the tower");
        assertThat(saved.getName()).isEqualTo(hero.getName());
        assertThat(characterRepository.getById(stranger.getId()).getName()).isEqualTo(stranger.getName());
    }

}
