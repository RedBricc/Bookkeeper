package vallterra.bookkeeper.backend.adventure;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

public record UpdateAdventureCommand(
        @NotBlank(message = "Choose an adventure.")
        String slug,

        @Nullable
        String name,

        @Nullable
        String contact,

        @Nullable
        String contactLink,

        @Nullable
        String location,

        @Nullable
        String locationLink,

        @Nullable
        String difficulty,

        @Nullable
        String description,

        @Nullable
        String dmNotes,

        @Nullable
        Integer points,

        @Nullable
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime completedAt,

        @Nullable
        String adventureNotes,

        @Nullable
        List<Integer> party
) {
}
