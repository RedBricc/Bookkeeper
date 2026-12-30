package vallterra.wiki;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import vallterra.bookkeeper.support.AbstractDatabaseIntegrationTest;
import vallterra.bookkeeper.test_record.factory.JooqTestRecordService;
import vallterra.bookkeeper.test_record.record.TestCharacter;
import vallterra.bookkeeper.test_record.record.TestVallterraUser;
import vallterra.bookkeeper.test_record.record.TestWikiUser;

@SpringBootTest(
        classes = WikiApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"server.address=127.0.0.1", "wiki.uploads=build/test-uploads", "server.servlet.session.persistent=false"}
)
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
@Import({WikiFixtures.class, JooqTestRecordService.class, TestCharacter.class, TestVallterraUser.class, TestWikiUser.class})
abstract class AbstractWikiIntegrationTest extends AbstractDatabaseIntegrationTest {

}
