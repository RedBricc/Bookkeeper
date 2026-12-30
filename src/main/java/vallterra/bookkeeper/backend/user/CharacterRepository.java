package vallterra.bookkeeper.backend.user;

import jakarta.validation.constraints.NotNull;
import org.jooq.generated.tables.pojos.Character;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

/**
 * Repository for {@link Character} records.
 * <p>
 * A character represents a user's in-game character. This repository is used to access
 * character-specific data.
 * </p>
 */
@Validated
public interface CharacterRepository {

    List<Character> findAll();

    Optional<Character> findById(@NotNull Integer id);

    @NotNull
    Character getById(@NotNull Integer id);

    Character save(@NotNull Character character);

}
