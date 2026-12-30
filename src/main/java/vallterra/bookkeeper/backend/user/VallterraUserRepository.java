package vallterra.bookkeeper.backend.user;

import jakarta.validation.constraints.NotNull;
import org.jooq.generated.tables.pojos.VallterraUser;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

/** Shared identity and preferences for linked Bookkeeper and wiki accounts. */
@Validated
public interface VallterraUserRepository {

    VallterraUser getById(@NotNull Integer vallterraUserId);

    VallterraUser save(@NotNull VallterraUser user);

    Optional<VallterraUser> findById(@NotNull Integer vallterraUserId);

    List<VallterraUser> findAll();

}
