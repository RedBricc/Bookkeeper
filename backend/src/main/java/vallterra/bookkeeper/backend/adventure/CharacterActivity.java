package vallterra.bookkeeper.backend.adventure;

public record CharacterActivity(
        Integer id,
        Integer adventureId,
        String slug,
        String questName,
        boolean inParty,
        String notes
) {
}
