package vallterra.bookkeeper.backend.user;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.exception.NoDataFoundException;
import org.jooq.generated.tables.pojos.BookkeeperUser;
import org.jooq.generated.tables.pojos.Character;
import org.jooq.generated.tables.pojos.VallterraUser;
import org.jooq.generated.tables.pojos.WikiUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import vallterra.bookkeeper.support.AbstractBookkeeperIntegrationTest;
import vallterra.bookkeeper.test_record.factory.JooqTestRecordService;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.jooq.generated.Tables.BOOKKEEPER_USER;
import static org.jooq.generated.Tables.CHARACTER;
import static org.jooq.generated.Tables.VALLTERRA_USER;
import static org.jooq.generated.Tables.WIKI_USER;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class UserPersistenceTest extends AbstractBookkeeperIntegrationTest {

    private final DSLContext db;
    private final JooqTestRecordService jooqTestRecordService;
    private final BookkeeperUserRepository bookkeeperUserRepository;
    private final VallterraUserRepository vallterraUserRepository;
    private final WikiUserRepository wikiUserRepository;
    private final CharacterRepository characterRepository;

    @Test
    void createsAndUpdatesSeparateAccountsForOnePlayer() {
        var name = UUID.randomUUID().toString();
        var player = vallterraUserRepository.save(new VallterraUser()
                .setPlayerName("Player")
                .setPrefersDark(true)
                .setAllowLarge(false)
                .setPrefersLarge(false));
        var manager = bookkeeperUserRepository.save(new BookkeeperUser()
                .setValleterraUserId(player.getId().longValue())
                .setUsername(name)
                .setPassword("fixture"));
        var wiki = wikiUserRepository.save(new WikiUser()
                .setVallterraUserId(player.getId())
                .setUsername(name)
                .setPassword("fixture"));

        vallterraUserRepository.save(player.setPlayerName(null).setPrefersDark(false));
        bookkeeperUserRepository.save(manager.setUsername("manager-" + name));
        wikiUserRepository.save(wiki.setUsername("wiki-" + name));

        assertThat(vallterraUserRepository.getById(player.getId())).isEqualTo(player);
        assertThat(bookkeeperUserRepository.getById(manager.getId())).isEqualTo(manager);
        assertThat(wikiUserRepository.getById(wiki.getId())).isEqualTo(wiki);

        // These repositories deliberately expose no account deletion API.
        db.deleteFrom(BOOKKEEPER_USER).where(BOOKKEEPER_USER.ID.eq(manager.getId())).execute();
        db.deleteFrom(WIKI_USER).where(WIKI_USER.ID.eq(wiki.getId())).execute();

        assertThrows(NoDataFoundException.class, () -> bookkeeperUserRepository.save(manager));
        assertThrows(NoDataFoundException.class, () -> wikiUserRepository.save(wiki));

        db.deleteFrom(VALLTERRA_USER).where(VALLTERRA_USER.ID.eq(player.getId())).execute();

        assertThrows(NoDataFoundException.class, () -> vallterraUserRepository.save(player));
    }

    @Test
    void editsOnlyTheSelectedCharacterAndRejectsAnObsoleteId() {
        var original = jooqTestRecordService.newTestCharacter().fetch();
        var copy = characterRepository.save(new Character(original).setId(null).setName("New character"));
        var updated = characterRepository.save(copy.setName("Updated character"));

        assertThat(characterRepository.getById(original.getId())).isEqualTo(original);
        assertThat(updated.getId()).isEqualTo(copy.getId());
        assertThat(characterRepository.getById(copy.getId()).getName()).isEqualTo("Updated character");

        db.deleteFrom(CHARACTER).where(CHARACTER.ID.eq(copy.getId())).execute();

        assertThrows(NoDataFoundException.class, () -> characterRepository.save(updated));
        assertThat(characterRepository.findById(copy.getId())).isEmpty();
    }

}
