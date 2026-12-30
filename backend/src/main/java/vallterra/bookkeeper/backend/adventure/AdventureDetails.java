package vallterra.bookkeeper.backend.adventure;

import jakarta.annotation.Nullable;
import org.jooq.generated.tables.pojos.Adventure;
import org.jooq.generated.tables.pojos.CharacterAdventure;
import org.jooq.generated.tables.pojos.Quest;
import vallterra.bookkeeper.backend.user.WikiCharacter;

import java.util.List;

public record AdventureDetails(
        Adventure adventure,

        Quest quest,

        List<AdventurePartyMember> party,

        @Nullable
        CharacterAdventure membership,

        List<WikiCharacter> members
) {

    @SuppressWarnings("unused") // Called from adventure.ftlh
    public boolean isInParty(Integer characterId) {
        return party.stream().anyMatch(member -> member.characterId().equals(characterId));
    }

}
