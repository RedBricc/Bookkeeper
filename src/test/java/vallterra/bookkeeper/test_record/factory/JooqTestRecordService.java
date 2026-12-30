package vallterra.bookkeeper.test_record.factory;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import vallterra.bookkeeper.test_record.record.TestCharacter;
import vallterra.bookkeeper.test_record.record.TestVallterraUser;
import vallterra.bookkeeper.test_record.record.TestWikiUser;

@Service
@RequiredArgsConstructor
public class JooqTestRecordService {

    private final ObjectProvider<TestCharacter> testCharacterProvider;
    private final ObjectProvider<TestWikiUser> testWikiUserProvider;
    private final ObjectProvider<TestVallterraUser> testVallterraUserProvider;

    public TestCharacter newTestCharacter() {
        return testCharacterProvider.getObject().createMinimal();
    }

    public TestWikiUser newTestWikiUser() {
        return testWikiUserProvider.getObject().createMinimal();
    }

    public TestWikiUser newFullTestWikiUser() {
        return testWikiUserProvider.getObject().createFull();
    }

    public TestVallterraUser newTestVallterraUser() {
        return testVallterraUserProvider.getObject().createMinimal();
    }

}
