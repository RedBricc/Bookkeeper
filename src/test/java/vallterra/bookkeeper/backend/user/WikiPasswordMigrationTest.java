package vallterra.bookkeeper.backend.user;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import vallterra.bookkeeper.support.AbstractBookkeeperIntegrationTest;
import vallterra.bookkeeper.test_record.factory.JooqTestRecordService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class WikiPasswordMigrationTest extends AbstractBookkeeperIntegrationTest {

    private final DSLContext db;
    private final PasswordEncoder passwordEncoder;
    private final JooqTestRecordService jooqTestRecordService;

    @Test
    void preservesWikiLoginsAndSaltsEveryPasswordSeparately() throws IOException {
        var password = "Eldoor āč ģ";
        var first = jooqTestRecordService.newTestWikiUser().update(user -> user.setPassword(password));
        var second = jooqTestRecordService.newTestWikiUser().update(user -> user.setPassword(password));

        upgradePasswords();

        var firstHash = first.fetch().getPassword();
        var secondHash = second.fetch().getPassword();
        assertThat(firstHash).isNotEqualTo(secondHash).doesNotContain(password);
        assertThat(passwordEncoder.matches(password, firstHash)).isTrue();
        assertThat(passwordEncoder.matches(password, secondHash)).isTrue();
        assertThat(passwordEncoder.matches("wrong", firstHash)).isFalse();
    }

    @Test
    void refusesToTruncateAnOversizePassword() {
        jooqTestRecordService.newTestWikiUser().update(user -> user.setPassword("ā".repeat(37)));

        assertThatThrownBy(this::upgradePasswords)
                .rootCause()
                .isInstanceOf(SQLException.class)
                .hasMessageContaining("72 bytes");
    }

    private void upgradePasswords() throws IOException {
        var resource = new ClassPathResource("db/migration/V31__hash_wiki_passwords.sql");
        var sql = resource.getContentAsString(StandardCharsets.UTF_8);
        db.connection(connection -> {
            try (var statement = connection.createStatement()) {
                statement.execute(sql);
            }
        });
    }

}
