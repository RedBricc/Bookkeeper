package vallterra.bookkeeper.backend.user;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.Set;

@Validated
public interface WikiPermissionRepository {

    WikiPermissions findBySubjects(@NotNull Set<String> subjects);

}
