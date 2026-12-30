package vallterra.bookkeeper.backend.adventure;

import jakarta.validation.constraints.NotNull;
import org.jooq.generated.tables.pojos.Adventure;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
public interface AdventureRepository {

    Optional<Adventure> findById(@NotNull Integer id);

    Optional<Adventure> findBySlug(@NotNull String slug);

    Adventure save(@NotNull Adventure adventure);

    void deleteById(@NotNull Integer id);

    List<Adventure> findByQuestId(@NotNull Integer questId);

    List<Adventure> findBySlugContaining(String slug);

}
