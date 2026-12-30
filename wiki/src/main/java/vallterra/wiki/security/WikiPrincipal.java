package vallterra.wiki.security;

import lombok.Getter;
import org.jooq.generated.tables.pojos.WikiUser;
import org.springframework.security.core.userdetails.User;

import java.io.Serial;
import java.util.List;

@Getter
final class WikiPrincipal extends User {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Integer wikiUserId;

    WikiPrincipal(WikiUser user) {
        super(
                user.getUsername(),
                user.getPassword(),
                List.of()
        );
        this.wikiUserId = user.getId();
    }

}
