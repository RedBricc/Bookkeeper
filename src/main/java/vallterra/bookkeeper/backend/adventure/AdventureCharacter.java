package vallterra.bookkeeper.backend.adventure;

public record AdventureCharacter(
        Integer id,
        Integer characterId,
        String notes,
        Boolean inParty,
        String name
) {
}
