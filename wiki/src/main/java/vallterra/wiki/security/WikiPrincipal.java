package vallterra.wiki.security;

import lombok.Getter;
import org.jooq.generated.tables.pojos.WikiUser;
import org.springframework.security.core.userdetails.User;

import java.time.Instant;
import java.util.List;

@Getter
final class WikiPrincipal extends User {

    private final Integer wikiUserId;
    private final Instant expiresAt;

    WikiPrincipal(WikiUser user, Instant expiresAt) {
        super(
                user.getUsername(),
                user.getPassword(),
                List.of()
        );
        this.wikiUserId = user.getId();
        this.expiresAt = expiresAt;
    }

}
