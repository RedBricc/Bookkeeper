package vallterra.bookkeeper.support;

import org.springframework.boot.test.context.SpringBootTest;
import vallterra.bookkeeper.BookkeeperApplication;

@SpringBootTest(classes = BookkeeperApplication.class)
public abstract class AbstractBookkeeperIntegrationTest extends AbstractDatabaseIntegrationTest {

}
