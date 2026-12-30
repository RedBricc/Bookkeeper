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

    Optional<Character> findById(@NotNull Integer id);

    Optional<Character> findByIdForUpdate(@NotNull Integer id);

    Optional<Character> findBySlug(@NotNull String slug);

    List<WikiCharacter> findByWikiUserId(@NotNull Integer wikiUserId);

    Optional<WikiCharacter> findLatestGuest();

    List<WikiCharacter> findGuildMembers();

    @NotNull
    Character getById(@NotNull Integer id);

    Character save(@NotNull Character character);

}
