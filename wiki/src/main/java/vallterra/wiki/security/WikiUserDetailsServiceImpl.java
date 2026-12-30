package vallterra.wiki.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vallterra.bookkeeper.backend.user.WikiUserRepository;

import java.time.Clock;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class WikiUserDetailsServiceImpl implements UserDetailsService {

    private final WikiUserRepository wikiUserRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        var user = wikiUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Wiki user not found"));

        return new WikiPrincipal(user, clock.instant().plus(Duration.ofHours(24)));
    }

}
