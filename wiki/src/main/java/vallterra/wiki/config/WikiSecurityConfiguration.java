package vallterra.wiki.config;

import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import vallterra.wiki.page.WikiPages;
import vallterra.wiki.security.WikiSession;

import java.time.Clock;

@Configuration
public class WikiSecurityConfiguration {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public SecurityFilterChain wikiSecurityFilterChain(HttpSecurity http,
                                                       WikiSession wikiSession,
                                                       ServerProperties serverProperties) throws Exception {
        var sessionCookie = serverProperties.getServlet().getSession().getCookie();
        http.authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
                .requestCache(AbstractHttpConfigurer::disable)
                .exceptionHandling(errors -> errors.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.FORBIDDEN)))
                .formLogin(form -> form.loginPage("/login")
                        .successHandler(wikiSession::loggedIn)
                        .failureHandler((_, response, _) -> response.setStatus(HttpStatus.UNAUTHORIZED.value())))
                .logout(logout -> logout.deleteCookies(sessionCookie.getName())
                        .logoutSuccessHandler((_, response, _) -> response.setHeader(WikiPages.HX_REDIRECT, "/login")));

        return http.build();
    }

}
