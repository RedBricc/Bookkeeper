package vallterra.bookkeeper.backend.user;

import org.jooq.generated.tables.pojos.Character;
import vallterra.bookkeeper.backend.adventure.AdventurePartyMember;
import vallterra.bookkeeper.backend.adventure.CharacterActivity;

import java.util.List;
import java.util.Map;

public record CharacterProfile(
        Character character,
        boolean canEdit,
        List<CharacterActivity> activity,
        Map<Integer, List<AdventurePartyMember>> parties
) {

    public List<AdventurePartyMember> party(Integer adventureId) {
        return parties.getOrDefault(adventureId, List.of());
    }

}
