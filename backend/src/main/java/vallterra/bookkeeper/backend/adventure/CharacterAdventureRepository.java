package vallterra.bookkeeper.backend.adventure;

import jakarta.validation.constraints.NotNull;
import org.jooq.generated.tables.pojos.CharacterAdventure;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Repository for managing {@link CharacterAdventure} records.
 * This repository manages the many-to-many relationship between characters and adventures.
 */
@Validated
public interface CharacterAdventureRepository {

    Optional<CharacterAdventure> findById(@NotNull Integer id);

    Optional<CharacterAdventure> findByIdForUpdate(@NotNull Integer id);

    Optional<CharacterAdventure> findActive(@NotNull Integer adventureId, @NotNull Integer characterId);

    List<CharacterActivity> findActivity(@NotNull Integer characterId, boolean shouldIncludeInactive, boolean shouldIncludeNotes);

    List<AdventurePartyMember> findActiveParty(@NotNull Set<Integer> adventureIds);

    void replaceParty(@NotNull Integer adventureId, @NotNull Set<Integer> characterIds);

    CharacterAdventure save(@NotNull CharacterAdventure characterAdventure);

    void deleteById(@NotNull Integer id);

    List<AdventureCharacter> findCharactersByAdventureId(@NotNull Integer adventureId);

}
