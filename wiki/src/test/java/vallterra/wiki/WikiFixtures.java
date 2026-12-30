package vallterra.wiki;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.generated.tables.pojos.Character;
import org.jooq.generated.tables.pojos.WikiUser;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import vallterra.bookkeeper.test_record.factory.JooqTestRecordService;
import vallterra.wiki.page.WikiPages;

import static org.jooq.generated.Tables.CASBIN_RULE;
import static org.jooq.generated.Tables.WIKI_USER_ROLE;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RequiredArgsConstructor
class WikiFixtures {

    static final String PASSWORD = "ValleyOfStars";

    private final DSLContext db;
    private final JooqTestRecordService jooqTestRecordService;
    private final PasswordEncoder passwordEncoder;
    private final MockMvc mockMvc;

    WikiUser account(String username, String... roles) {
        var user = jooqTestRecordService.newTestWikiUser()
                .update(record -> record.setUsername(username).setPassword(passwordEncoder.encode(PASSWORD)))
                .fetch();
        for (var role : roles) {
            db.insertInto(WIKI_USER_ROLE)
                    .set(WIKI_USER_ROLE.WIKI_USER_ID, user.getId())
                    .set(WIKI_USER_ROLE.ROLE, role)
                    .execute();
        }

        return user;
    }

    Character character(WikiUser user, String name) {
        return jooqTestRecordService.newTestCharacter()
                .update(character -> character.setWikiUserId(user.getId())
                        .setName(name)
                        .setShortName(name)
                        .setSlug(name)
                        .setNotes("Private notes for " + name))
                .fetch();
    }

    void allow(String subject, String path, String action) {
        db.insertInto(CASBIN_RULE)
                .set(CASBIN_RULE.P_TYPE, "p")
                .set(CASBIN_RULE.V0, subject)
                .set(CASBIN_RULE.V1, path)
                .set(CASBIN_RULE.V2, action)
                .execute();
    }

    MockHttpSession login(WikiUser user) throws Exception {
        return login(user, WikiPages.HOME);
    }

    MockHttpSession login(WikiUser user, String destination) throws Exception {
        var session = new MockHttpSession();
        var result = mockMvc.perform(withCsrf(session, post("/login"))
                        .param("username", user.getUsername())
                        .param("password", PASSWORD))
                .andExpect(status().isOk())
                .andExpect(header().string("HX-Redirect", destination))
                .andReturn();

        return (MockHttpSession) result.getRequest().getSession(false);
    }

    MockHttpServletRequestBuilder withCsrf(MockHttpSession session, MockHttpServletRequestBuilder request) throws Exception {
        var page = mockMvc.perform(get("/login").session(session))
                .andExpect(status().isOk())
                .andReturn();
        var token = (CsrfToken) page.getRequest().getAttribute(CsrfToken.class.getName());
        assertNotNull(token);

        return request.session(session).header(token.getHeaderName(), token.getToken());
    }

}
