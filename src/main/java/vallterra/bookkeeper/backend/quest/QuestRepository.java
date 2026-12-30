package vallterra.bookkeeper.backend.quest;

import jakarta.validation.constraints.NotNull;
import org.jooq.generated.tables.pojos.Quest;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
public interface QuestRepository {

    List<Quest> findAll();

    Optional<Quest> findById(@NotNull Integer id);

    Quest save(@NotNull Quest quest);

    void deleteById(@NotNull Integer id);

    List<Quest> findByNameContaining(String name);

    List<Quest> findByLocationContaining(String location);

}
