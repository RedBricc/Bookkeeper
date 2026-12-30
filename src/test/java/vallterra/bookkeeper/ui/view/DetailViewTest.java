package vallterra.bookkeeper.ui.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEvent;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.Strings;
import org.jooq.generated.tables.pojos.Quest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import vallterra.bookkeeper.backend.adventure.AdventureRepository;
import vallterra.bookkeeper.backend.adventure.CharacterAdventureRepository;
import vallterra.bookkeeper.backend.quest.QuestRepository;
import vallterra.bookkeeper.support.AbstractBookkeeperIntegrationTest;
import vallterra.bookkeeper.ui.view.adventure.AdventureDetailView;
import vallterra.bookkeeper.ui.view.quest.QuestDetailView;

import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class DetailViewTest extends AbstractBookkeeperIntegrationTest {

    private final QuestRepository questRepository;
    private final AdventureRepository adventureRepository;
    private final CharacterAdventureRepository characterAdventureRepository;

    @Test
    void editingQuestKeepsPointsOnInvalidInputAndPersistsValidChanges() {
        var quest = questRepository.save(new Quest()
                .setName("Quest")
                .setLocation("Eldoor")
                .setPoints(5));
        var view = new QuestDetailView(questRepository, adventureRepository);
        view.setParameter(mock(BeforeEvent.class), quest.getId());

        textField(view, "Name").setValue("Revised quest");
        textField(view, "Points").setValue("invalid");
        save(view);

        var updated = questRepository.findById(quest.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Revised quest");
        assertThat(updated.getPoints()).isEqualTo(5);

        textField(view, "Points").setValue("8");
        save(view);

        assertThat(questRepository.findById(quest.getId()).orElseThrow().getPoints()).isEqualTo(8);
    }

    @Test
    void createsAQuestFromAnEmptyEditor() {
        var name = UUID.randomUUID().toString();
        var view = new QuestDetailView(questRepository, adventureRepository);
        view.setParameter(mock(BeforeEvent.class), null);

        textField(view, "Name").setValue(name);
        textField(view, "Location").setValue("Eldoor");
        save(view);

        assertThat(questRepository.findByNameContaining(name))
                .singleElement()
                .extracting(Quest::getLocation)
                .isEqualTo("Eldoor");
    }

    @Test
    void savingANewAdventureTwiceEditsTheSameRow() {
        var view = new AdventureDetailView(
                adventureRepository,
                questRepository,
                characterAdventureRepository
        );
        view.setParameter(mock(BeforeEvent.class), null);

        var slug = UUID.randomUUID().toString();
        textField(view, "Slug").setValue(slug);
        save(view);

        var original = adventureRepository.findBySlugContaining(slug).getFirst();
        children(view, TextArea.class).findFirst().orElseThrow().setValue("Revised notes");
        save(view);

        assertThat(adventureRepository.findBySlugContaining(slug))
                .singleElement()
                .satisfies(saved -> {
                    assertThat(saved.getId()).isEqualTo(original.getId());
                    assertThat(saved.getCreatedAt()).isEqualTo(original.getCreatedAt());
                    assertThat(saved.getNotes()).isEqualTo("Revised notes");
                });
    }

    private TextField textField(Component view, String label) {
        return children(view, TextField.class)
                .filter(field -> Strings.CS.equals(label, field.getLabel()))
                .findFirst()
                .orElseThrow();
    }

    private void save(Component view) {
        children(view, Button.class)
                .filter(button -> Strings.CS.equals("Save", button.getText()))
                .findFirst()
                .orElseThrow()
                .click();
    }

    private <T extends Component> Stream<T> children(Component parent, Class<T> type) {
        return parent.getChildren()
                .flatMap(child -> type.isInstance(child)
                        ? Stream.of(type.cast(child))
                        : children(child, type));
    }

}
