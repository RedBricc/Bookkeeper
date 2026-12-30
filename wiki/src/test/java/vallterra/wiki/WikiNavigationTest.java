package vallterra.wiki;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.generated.tables.pojos.WikiUser;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vallterra.bookkeeper.backend.user.CharacterRepository;
import vallterra.wiki.notes.WikiNavigation;
import vallterra.wiki.page.WikiPages;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.jooq.generated.Tables.CASBIN_RULE;
import static org.jooq.generated.Tables.CHARACTER;
import static org.jooq.generated.Tables.VALLTERRA_USER;
import static org.jooq.generated.Tables.WIKI_USER;
import static org.jooq.generated.Tables.WIKI_USER_ROLE;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static vallterra.wiki.notes.WikiNoteApi.NOTE_VERSION;

// The PostgreSQL listener must observe real commits from a separate connection.
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class WikiNavigationTest extends AbstractWikiIntegrationTest {

    private static final String ROLE = "NavigationReader";
    private static final String OTHER_ROLE = "NavigationWriter";

    private final DSLContext db;
    private final MockMvc mockMvc;
    private final WikiFixtures wikiFixtures;
    private final CharacterRepository characterRepository;
    private final List<WikiUser> accounts = new ArrayList<>();

    @AfterEach
    void removeReaders() {
        var ids = accounts.stream().map(WikiUser::getId).toList();
        var preferences = accounts.stream().map(WikiUser::getVallterraUserId).toList();
        db.deleteFrom(CASBIN_RULE).where(CASBIN_RULE.V0.in(ROLE, OTHER_ROLE)).execute();
        db.deleteFrom(WIKI_USER_ROLE).where(WIKI_USER_ROLE.WIKI_USER_ID.in(ids)).execute();
        db.deleteFrom(CHARACTER).where(CHARACTER.WIKI_USER_ID.in(ids)).execute();
        db.deleteFrom(WIKI_USER).where(WIKI_USER.ID.in(ids)).execute();
        db.deleteFrom(VALLTERRA_USER).where(VALLTERRA_USER.ID.in(preferences)).execute();
        accounts.clear();
    }

    @Test
    void validatesOnlyTheCurrentNoteAndReplacesStaleFragments() throws Exception {
        allowReader();
        var session = reader("Navigator", ROLE);
        var version = cachedVersion(session);
        var same = validate(session, version);
        assertThat(same.getStatus()).isEqualTo(204);
        assertThat(same.getContentAsByteArray()).isEmpty();
        assertThat(same.getCookie("WIKI_SESSION")).isNotNull();

        var other = mockMvc.perform(get(WikiNavigation.GUILD).session(session)).andReturn().getResponse();
        var changed = validate(session, other.getHeader(NOTE_VERSION));
        assertThat(changed.getStatus()).isEqualTo(200);
        assertThat(changed.getHeader(NOTE_VERSION)).isEqualTo(version);
        assertThat(changed.getContentAsString()).contains("Guide to Eldoor", "hx-swap-oob").doesNotContain("<html");

        mockMvc.perform(post(WikiPages.HOME).session(session).header(NOTE_VERSION, version))
                .andExpect(status().isForbidden());
    }

    @Test
    void revokingOneUsersRoleInvalidatesOnlyTheirPreviouslyVisibleNotes() throws Exception {
        allowReader();
        var first = reader("FirstReader", ROLE);
        var second = reader("SecondReader", ROLE);
        var firstVersion = cachedVersion(first);
        var secondVersion = cachedVersion(second);
        assertThat(firstVersion).isNotEqualTo(secondVersion);

        db.deleteFrom(WIKI_USER_ROLE)
                .where(WIKI_USER_ROLE.WIKI_USER_ID.eq(accounts.getFirst().getId()))
                .execute();

        await().untilAsserted(() -> assertHidden(validate(first, firstVersion)));
        assertThat(validate(second, secondVersion).getStatus()).isEqualTo(204);
    }

    @Test
    void movingAPermissionEvictsBothSubjects() throws Exception {
        allowReader();
        var first = reader("OldSubject", ROLE);
        var second = reader("NewSubject", OTHER_ROLE);
        var version = cachedVersion(first);
        assertHidden(validate(second, version));

        db.update(CASBIN_RULE)
                .set(CASBIN_RULE.V0, OTHER_ROLE)
                .where(CASBIN_RULE.V0.eq(ROLE))
                .execute();

        await().untilAsserted(() -> {
            assertHidden(validate(first, version));
            assertThat(validate(second, version).getContentAsString()).contains("Guide to Eldoor");
        });
    }

    @Test
    void aCharacterEditRefreshesItsOwnerAndTheGuildWithoutDiscardingOtherReadersGuides() throws Exception {
        allowReader();
        var owner = reader("CharacterOwner", ROLE);
        var visitor = reader("GuildVisitor", ROLE);
        var ownerVersion = cachedVersion(owner);
        var visitorVersion = cachedVersion(visitor);
        var guild = mockMvc.perform(get(WikiNavigation.GUILD).session(visitor)).andReturn().getResponse();
        assertThat(guild.getContentAsString()).contains("CharacterOwner");

        var character = characterRepository.findBySlug("CharacterOwner").orElseThrow();
        characterRepository.save(character.setName("NewMemberName").setShortName("NewShortName"));

        await().untilAsserted(() -> {
            assertThat(validate(owner, ownerVersion).getStatus()).isEqualTo(200);
            var updated = mockMvc.perform(get(WikiNavigation.GUILD).session(visitor)).andReturn().getResponse();
            assertThat(updated.getHeader(NOTE_VERSION)).isNotEqualTo(guild.getHeader(NOTE_VERSION));
            assertThat(updated.getContentAsString()).contains("NewMemberName");
            assertThat(displayName(owner)).isEqualTo("NewShortName");
        });
        assertThat(validate(visitor, visitorVersion).getStatus()).isEqualTo(204);
    }

    @Test
    void selectingACharacterKeepsTheTwoViewsSeparateAndEditsInvalidateBoth() throws Exception {
        allowReader();
        var user = wikiFixtures.account("TwoCharacters", ROLE);
        accounts.add(user);
        var first = wikiFixtures.character(user, "FirstChoice");
        var second = wikiFixtures.character(user, "SecondChoice");
        var session = wikiFixtures.login(user, "/select-character");

        selectCharacter(session, first.getId());
        var firstVersion = cachedVersion(session);
        assertThat(displayName(session)).isEqualTo("FirstChoice");

        selectCharacter(session, second.getId());
        var secondVersion = cachedVersion(session);
        assertThat(secondVersion).isNotEqualTo(firstVersion);
        assertThat(displayName(session)).isEqualTo("SecondChoice");

        characterRepository.save(first.setShortName("Renamed"));
        await().untilAsserted(() -> assertThat(validate(session, secondVersion).getStatus()).isEqualTo(200));

        selectCharacter(session, first.getId());
        assertThat(validate(session, firstVersion).getStatus()).isEqualTo(200);
        assertThat(displayName(session)).isEqualTo("Renamed");
    }

    @Test
    void refreshesReadersUsingTheGuestCharacterWithoutEvictingAnOwnedCharacter() throws Exception {
        allowReader();
        var guest = wikiFixtures.account("Guest");
        accounts.add(guest);
        var traveler = wikiFixtures.character(guest, "Traveler");
        var admin = wikiFixtures.account(
                "VisitingAdmin",
                "Admin",
                ROLE
        );
        accounts.add(admin);
        var visitor = wikiFixtures.login(admin);
        var owner = reader("HasCharacter", ROLE);
        var ownerVersion = cachedVersion(owner);
        assertThat(displayName(visitor)).isEqualTo("Traveler");

        var character = characterRepository.findBySlug("HasCharacter").orElseThrow();
        characterRepository.save(character.setNotes("New private notes"));
        characterRepository.save(traveler.setShortName("Wanderer"));

        await().untilAsserted(() -> assertThat(displayName(visitor)).isEqualTo("Wanderer"));
        assertThat(validate(owner, ownerVersion).getStatus()).isEqualTo(204);
    }

    private void selectCharacter(MockHttpSession session, Integer characterId) throws Exception {
        var request = post("/profile/select-character").param("characterId", characterId.toString());
        mockMvc.perform(wikiFixtures.withCsrf(session, request)).andExpect(status().isOk());
    }

    private String displayName(MockHttpSession session) throws Exception {
        var page = mockMvc.perform(get(WikiPages.HOME).session(session)).andReturn().getResponse();

        return Jsoup.parse(page.getContentAsString()).select("#profile-widget .username").text();
    }

    private void allowReader() {
        wikiFixtures.allow(
                ROLE,
                "/notes/*",
                "view"
        );
    }

    private MockHttpSession reader(String name, String role) throws Exception {
        var user = wikiFixtures.account(name, role);
        accounts.add(user);
        wikiFixtures.character(user, name);

        return wikiFixtures.login(user);
    }

    private String cachedVersion(MockHttpSession session) throws Exception {
        var request = post(WikiPages.HOME).header("X-Wiki-Preload", "1");
        var response = mockMvc.perform(wikiFixtures.withCsrf(session, request))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse();
        var version = response.getHeader(NOTE_VERSION);
        assertThat(version).isNotBlank();

        return version;
    }

    private MockHttpServletResponse validate(MockHttpSession session, String version) throws Exception {
        var request = post(WikiPages.HOME).header(NOTE_VERSION, version);

        return mockMvc.perform(wikiFixtures.withCsrf(session, request)).andReturn().getResponse();
    }

    private void assertHidden(MockHttpServletResponse response) throws UnsupportedEncodingException {
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getHeader(NOTE_VERSION)).isNull();
        assertThat(response.getContentAsString()).contains("might know more").doesNotContain("the illustrious heart");
    }

}
