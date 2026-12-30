package vallterra.bookkeeper.backend.user;

import jakarta.validation.constraints.NotNull;
import org.jooq.generated.tables.pojos.VallterraUser;
import org.springframework.validation.annotation.Validated;

/** Shared identity and preferences for linked Bookkeeper and wiki accounts. */
@Validated
public interface VallterraUserRepository {

    VallterraUser getById(@NotNull Integer vallterraUserId);

    VallterraUser save(@NotNull VallterraUser user);

}
