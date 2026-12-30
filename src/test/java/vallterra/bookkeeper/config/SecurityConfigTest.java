package vallterra.bookkeeper.config;

import jakarta.servlet.Filter;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import lombok.RequiredArgsConstructor;
import org.jooq.generated.tables.pojos.BookkeeperUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import vallterra.bookkeeper.backend.role.BookkeeperUserRoleRepository;
import vallterra.bookkeeper.backend.user.BookkeeperUserRepository;
import vallterra.bookkeeper.support.AbstractDatabaseIntegrationTest;
import vallterra.bookkeeper.test_record.factory.JooqTestRecordService;

import java.io.IOException;
import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        // Vaadin's dev server checks the exact productionMode property during servlet startup.
        properties = {"server.address=127.0.0.1", "vaadin.productionMode=true"}
)
class SecurityConfigTest extends AbstractDatabaseIntegrationTest {

    private final ServletContext servletContext;
    private final Filter springSecurityFilterChain;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JooqTestRecordService jooqTestRecordService;
    private final BookkeeperUserRepository bookkeeperUserRepository;
    private final BookkeeperUserRoleRepository bookkeeperUserRoleRepository;

    @ParameterizedTest
    @ValueSource(strings = {"/login", "/public", "/public/", "/public/images/icon.webp"})
    void allowsAnonymousAccess(String path) throws ServletException, IOException {
        var chain = new MockFilterChain();
        var response = getPage(path, chain);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(chain.getRequest()).isNotNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/quests", "/characters", "/publicity"})
    void redirectsAnonymousVisitorsToLogin(String path) throws ServletException, IOException {
        var chain = new MockFilterChain();
        var response = getPage(path, chain);

        assertThat(response.getRedirectedUrl()).endsWith("/login");
        assertThat(chain.getRequest()).isNull();
    }

    @Test
    void loginFormCreatesASessionThatCanReachProtectedPages() throws ServletException, IOException {
        var username = "Login-" + UUID.randomUUID();
        var password = UUID.randomUUID().toString();
        bookkeeperUserRepository.save(new BookkeeperUser()
                .setUsername(username)
                .setPassword(passwordEncoder.encode(password)));

        var login = request("POST", "/login");
        login.addParameter("username", username);
        login.addParameter("password", password);
        var response = new MockHttpServletResponse();
        springSecurityFilterChain.doFilter(
                login,
                response,
                new MockFilterChain()
        );

        assertThat(response.getRedirectedUrl()).isNotNull().doesNotContain("error");
        var session = login.getSession(false);
        assertThat(session).isNotNull();

        var page = request("GET", "/quests");
        page.setSession(session);
        var chain = new MockFilterChain();
        springSecurityFilterChain.doFilter(
                page,
                new MockHttpServletResponse(),
                chain
        );

        assertThat(chain.getRequest()).isNotNull();
    }

    private MockHttpServletRequest request(String method, String path) {
        var request = new MockHttpServletRequest(
                servletContext,
                method,
                path
        );
        request.setServletPath(path);
        request.addHeader("Accept", "text/html");

        return request;
    }

    private MockHttpServletResponse getPage(String path, MockFilterChain chain) throws ServletException, IOException {
        var request = request("GET", path);
        var response = new MockHttpServletResponse();
        springSecurityFilterChain.doFilter(
                request,
                response,
                chain
        );

        return response;
    }

    @Test
    void rejectsWikiCredentialsWithoutABookkeeperAccount() {
        var password = UUID.randomUUID().toString();
        var user = jooqTestRecordService.newFullTestWikiUser()
                .updateAndFetch(wiki -> wiki.setPassword(passwordEncoder.encode(password)));
        var token = UsernamePasswordAuthenticationToken.unauthenticated(user.getUsername(), password);

        assertThrows(BadCredentialsException.class, () -> authenticationManager.authenticate(token));
    }

    @Test
    void authenticatesBookkeeperAccountsIgnoringUsernameCaseAndLoadingRoles() {
        var username = "Player-" + UUID.randomUUID();
        var password = UUID.randomUUID().toString();
        var user = bookkeeperUserRepository.save(new BookkeeperUser()
                .setUsername(username)
                .setPassword(passwordEncoder.encode(password)));
        bookkeeperUserRoleRepository.addRole(user.getId(), "Editor");

        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(username.toLowerCase(Locale.ROOT), password));

        assertThat(authentication.isAuthenticated()).isTrue();
        assertThat(authentication.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_Editor");
        assertThrows(BadCredentialsException.class, () -> authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(username, "incorrect")));
    }

}
