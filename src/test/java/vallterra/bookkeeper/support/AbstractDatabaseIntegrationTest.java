package vallterra.bookkeeper.support;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import vallterra.bookkeeper.test_record.record.JooqTestRecord;

import java.util.concurrent.atomic.AtomicBoolean;

@Transactional
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class AbstractDatabaseIntegrationTest extends AbstractTest {

    @SuppressWarnings("resource") // Testcontainers stops this shared database after the test JVM exits.
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17")
            .withDatabaseName("test_db")
            .withUsername("bookkeeper")
            .withPassword("test");
    private static final AtomicBoolean INITIALIZED = new AtomicBoolean();

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @BeforeAll
    void seedDatabase(@Autowired ObjectProvider<JooqTestRecord<?, ?, ?, ?>> fixtures) {
        if (INITIALIZED.getAndSet(true)) {
            return;
        }

        // Include related and unrelated rows so coincident primary keys cannot mask a bad join.
        fixtures.stream().forEach(JooqTestRecord::createMinimal);
        fixtures.stream().forEach(JooqTestRecord::createFull);
    }

}
