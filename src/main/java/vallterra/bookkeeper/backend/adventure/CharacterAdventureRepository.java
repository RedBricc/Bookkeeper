package vallterra.bookkeeper.backend.adventure;

import jakarta.validation.constraints.NotNull;
import org.jooq.generated.tables.pojos.CharacterAdventure;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing {@link CharacterAdventure} records.
 * This repository manages the many-to-many relationship between characters and adventures.
 */
@Validated
public interface CharacterAdventureRepository {

    Optional<CharacterAdventure> findById(@NotNull Integer id);

    CharacterAdventure save(@NotNull CharacterAdventure characterAdventure);

    void deleteById(@NotNull Integer id);

    List<AdventureCharacter> findCharactersByAdventureId(@NotNull Integer adventureId);

}
