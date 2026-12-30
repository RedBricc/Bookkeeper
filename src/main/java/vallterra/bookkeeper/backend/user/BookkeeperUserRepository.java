package vallterra.bookkeeper.backend.user;

import jakarta.validation.constraints.NotNull;
import org.jooq.generated.tables.pojos.BookkeeperUser;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

/** Accounts that can sign in to Bookkeeper. Wiki credentials are stored separately. */
@Validated
public interface BookkeeperUserRepository {

    BookkeeperUser getById(@NotNull Integer bookkeeperUserId);

    BookkeeperUser save(@NotNull BookkeeperUser user);

    Optional<BookkeeperUser> findById(@NotNull Integer bookkeeperUserId);

    Optional<BookkeeperUser> findByUsernameIgnoreCase(@NotNull String username);

}
