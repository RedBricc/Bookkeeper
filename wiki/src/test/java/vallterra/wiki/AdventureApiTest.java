package vallterra.wiki;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.generated.tables.pojos.Adventure;
import org.jooq.generated.tables.pojos.Character;
import org.jooq.generated.tables.pojos.CharacterAdventure;
import org.jooq.generated.tables.pojos.Quest;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import vallterra.bookkeeper.backend.adventure.AdventureRepository;
import vallterra.bookkeeper.backend.adventure.CharacterAdventureRepository;
import vallterra.bookkeeper.backend.quest.QuestRepository;
import vallterra.bookkeeper.backend.user.CharacterRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class AdventureApiTest extends AbstractWikiIntegrationTest {

    private final DSLContext db;
    private final CharacterRepository characterRepository;
    private final MockMvc mockMvc;
    private final WikiFixtures wikiFixtures;
    private final QuestRepository questRepository;
    private final AdventureRepository adventureRepository;
    private final CharacterAdventureRepository characterAdventureRepository;

    private Character hero;
    private Character stranger;
    private Quest quest;
    private Adventure adventure;
    private CharacterAdventure membership;
    private MockHttpSession session;

    @BeforeEach
    void createParty() throws Exception {
        var user = wikiFixtures.account("PlayerOne", "player");
        hero = wikiFixtures.character(user, "Aria");
        stranger = wikiFixtures.character(wikiFixtures.account("PlayerTwo"), "Bryn");
        session = wikiFixtures.login(user);

        quest = questRepository.save(new Quest()
                .setName("Reclaim the tower")
                .setLocation("Eldoor")
                .setDifficulty("B")
                .setContact("The guildmaster")
                .setContactLink("notes/Thaldrin.md")
                .setDescription("**Danger** ahead <script>unsafe()</script>")
                .setDmNotes("A secret entrance")
                .setPoints(15));
        adventure = adventureRepository.save(new Adventure()
                .setQuestId(quest.getId())
                .setSlug("tower")
                .setNotes("Cross the **river** to [town](../notes/Town.md). See [more](https://example.org/notes/test) and [map](#map)."));
        membership = characterAdventureRepository.save(new CharacterAdventure()
                .setCharacterId(hero.getId())
                .setAdventureId(adventure.getId())
                .setNotes("My plan")
                .setInParty(true));
    }

    @Test
    void rendersPartyAndMarkdownWithoutLeakingPersonalOrDmNotes() throws Exception {
        var publicPage = mockMvc.perform(get("/adventure/tower")).andExpect(status().isOk()).andReturn();
        var html = Jsoup.parse(publicPage.getResponse().getContentAsString());
        assertThat(html.select("#adventure strong").eachText()).containsExactly("Danger", "river");
        assertThat(html.select("#adventure script")).isEmpty();
        var links = html.select(".notes-section-container a");
        assertThat(links.eachAttr("href")).containsExactly(
                "/notes/Town.md",
                "https://example.org/notes/test",
                "#map"
        );
        assertThat(links.eachAttr("hx-post")).containsExactly("/notes/Town.md");
        assertThat(html.select(links.attr("hx-target"))).hasSize(1);
        assertThat(html.select("#related-links a").eachAttr("href")).contains("/profile?character=Aria", "/notes/Thaldrin.md");
        assertThat(html.text()).doesNotContain("My plan", "A secret entrance");

        var profile = mockMvc.perform(get("/profile?character=Aria")).andExpect(status().isOk()).andReturn();
        assertThat(profile.getResponse().getContentAsString()).contains("Reclaim the tower", "Aria").doesNotContain("My plan");

        var privatePage = mockMvc.perform(get("/adventure/tower").session(session)).andExpect(status().isOk()).andReturn();
        assertThat(privatePage.getResponse().getContentAsString()).contains("My plan").doesNotContain("A secret entrance");
    }

    @Test
    void limitsAdventureEditingToAdminsAndPersonalNotesToTheSelectedCharacter() throws Exception {
        mockMvc.perform(wikiFixtures.withCsrf(session, post("/adventure/edit?slug=tower"))).andExpect(status().isUnauthorized());

        var attempt = post("/adventure/update?slug=tower").param("name", "Denied");
        mockMvc.perform(wikiFixtures.withCsrf(session, attempt)).andExpect(status().isUnauthorized());

        var other = characterAdventureRepository.save(new CharacterAdventure()
                .setCharacterId(stranger.getId())
                .setAdventureId(adventure.getId())
                .setInParty(true)
                .setNotes("Private"));
        var wrong = post("/adventure/user-notes/update")
                .param("characterAdventureId", other.getId().toString())
                .param("characterAdventureNotes", "Wrong");
        mockMvc.perform(wikiFixtures.withCsrf(session, wrong)).andExpect(status().isForbidden());

        var update = post("/adventure/user-notes/update")
                .param("characterAdventureId", membership.getId().toString())
                .param("characterAdventureNotes", "A better plan");
        var result = mockMvc.perform(wikiFixtures.withCsrf(session, update)).andExpect(status().isOk()).andReturn();
        assertThat(result.getResponse().getContentAsString()).contains("submit-result-" + membership.getId(), "Updated!");

        var profile = mockMvc.perform(get("/profile").session(session)).andExpect(status().isOk()).andReturn();
        assertThat(profile.getResponse().getContentAsString()).contains("A better plan", "Reclaim the tower").doesNotContain("Private");
        assertThat(questRepository.findById(quest.getId()).orElseThrow().getName()).isEqualTo(quest.getName());
        assertThat(characterAdventureRepository.findById(other.getId()).orElseThrow().getNotes()).isEqualTo("Private");
    }

    @Test
    void theWikiDatabaseRoleCannotCreateACharacter() {
        var another = new Character(hero).setId(null).setName("Another").setSlug("another");
        db.execute("set local role wiki");

        assertThatThrownBy(() -> characterRepository.save(another))
                .rootCause()
                .isInstanceOfSatisfying(SQLException.class, error -> assertThat(error.getSQLState()).isEqualTo("42501"));
    }

    @Test
    void savesQuestMapAndSparsePartySelectionAndRestoresNotesWhenAMemberReturns() throws Exception {
        var dungeonMaster = wikiFixtures.account("DungeonMaster", "Admin");
        db.execute("set local role wiki");
        var admin = wikiFixtures.login(dungeonMaster);
        var editor = mockMvc.perform(wikiFixtures.withCsrf(admin, post("/adventure/edit?slug=tower")))
                .andExpect(status().isOk())
                .andReturn();
        var form = Jsoup.parse(editor.getResponse().getContentAsString());
        assertThat(form.select("input[checked]").attr("value")).isEqualTo(hero.getId().toString());
        assertThat(form.select("textarea[name=dmNotes]").text()).isEqualTo("A secret entrance");

        var bytes = new ClassPathResource("wiki/assets/static/logo_64.webp").getContentAsByteArray();
        var map = new MockMultipartFile(
                "map",
                "tower.webp",
                "image/webp",
                bytes
        );
        var update = multipart("/adventure/update?slug=tower")
                .file(map)
                .param("party[3]", stranger.getId().toString())
                .param("points", "25")
                .param("completedAt", "2026-03-04T05:06")
                .param("locationLink", "/notes/Eldoor.md")
                .param("dmNotes", "The door opens")
                .param("adventureNotes", "The tower is safe");
        var saved = mockMvc.perform(wikiFixtures.withCsrf(admin, update)).andExpect(status().isOk()).andReturn();
        var result = Jsoup.parse(saved.getResponse().getContentAsString());
        assertThat(result.text()).contains(
                "The door opens",
                "The tower is safe",
                "Bryn"
        );
        var path = result.select("#map img").attr("src");
        assertThat(path).startsWith("/assets/uploaded/adventure_maps/tower-");
        mockMvc.perform(get(path)).andExpect(status().isOk());

        var updatedQuest = questRepository.findById(quest.getId()).orElseThrow();
        assertThat(updatedQuest.getPoints()).isEqualTo(25);
        assertThat(updatedQuest.getCompletedAt()).isEqualTo(LocalDateTime.parse("2026-03-04T05:06"));
        assertThat(updatedQuest.getLocationLink()).isEqualTo("notes/Eldoor.md");
        assertThat(updatedQuest.getName()).isEqualTo(quest.getName());
        assertThat(characterAdventureRepository.findActive(adventure.getId(), hero.getId())).isEmpty();
        assertThat(characterAdventureRepository.findActive(adventure.getId(), stranger.getId())).isPresent();

        var inactive = post("/adventure/user-notes/update")
                .param("characterAdventureId", membership.getId().toString())
                .param("characterAdventureNotes", "Attempt while absent");
        mockMvc.perform(wikiFixtures.withCsrf(session, inactive)).andExpect(status().isForbidden());

        var rejoin = post("/adventure/update?slug=tower").param("party[0]", hero.getId().toString()).param("completedAt", "");
        mockMvc.perform(wikiFixtures.withCsrf(admin, rejoin)).andExpect(status().isOk());

        var restored = characterAdventureRepository.findActive(adventure.getId(), hero.getId()).orElseThrow();
        assertThat(restored.getId()).isEqualTo(membership.getId());
        assertThat(restored.getNotes()).isEqualTo("My plan");
        assertThat(questRepository.findById(quest.getId()).orElseThrow().getCompletedAt()).isNull();
        assertThat(adventureRepository.findBySlug("tower").orElseThrow().getMap()).isEqualTo(path);

        var clear = post("/adventure/update?slug=tower");
        mockMvc.perform(wikiFixtures.withCsrf(admin, clear)).andExpect(status().isOk());
        assertThat(characterAdventureRepository.findActive(adventure.getId(), hero.getId())).isEmpty();
        assertThat(characterAdventureRepository.findActive(adventure.getId(), stranger.getId())).isEmpty();
        assertThat(characterAdventureRepository.findById(membership.getId()).orElseThrow().getNotes()).isEqualTo("My plan");
    }

}
