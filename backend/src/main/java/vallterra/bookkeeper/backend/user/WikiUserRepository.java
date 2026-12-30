package vallterra.bookkeeper.backend.user;

import jakarta.validation.constraints.NotNull;
import org.jooq.generated.tables.pojos.WikiUser;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Validated
public interface WikiUserRepository {

    Optional<WikiUser> findByUsername(@NotNull String username);

    Optional<WikiAccount> findAccountById(@NotNull Integer wikiUserId);

    Optional<WikiAccount> findGuest();

    WikiUser getById(@NotNull Integer wikiUserId);

    WikiUser save(@NotNull WikiUser user);

}
