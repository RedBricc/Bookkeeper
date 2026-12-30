package vallterra.bookkeeper.backend.image;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.nio.file.Path;
import java.util.Optional;

@Validated
public interface WikiImageService {

    String save(@NotNull WikiImageType type, @NotNull String slug, @NotNull byte[] content);

    Optional<Path> find(@NotNull String folder, @NotNull String filename);

}
