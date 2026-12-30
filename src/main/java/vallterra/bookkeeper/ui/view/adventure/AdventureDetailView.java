package vallterra.bookkeeper.ui.view.adventure;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.Route;
import jakarta.annotation.Nullable;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import org.jooq.generated.tables.pojos.Adventure;
import org.jooq.generated.tables.pojos.Quest;
import vallterra.bookkeeper.backend.adventure.AdventureCharacter;
import vallterra.bookkeeper.backend.adventure.AdventureRepository;
import vallterra.bookkeeper.backend.adventure.CharacterAdventureRepository;
import vallterra.bookkeeper.backend.quest.QuestRepository;
import vallterra.bookkeeper.ui.MainLayout;

import java.util.Objects;

@Route(value = "adventure", layout = MainLayout.class)
@PermitAll
@RequiredArgsConstructor
public class AdventureDetailView extends VerticalLayout implements HasUrlParameter<Integer> {

    private final AdventureRepository adventureRepository;
    private final QuestRepository questRepository;
    private final CharacterAdventureRepository characterAdventureRepository;

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter @Nullable Integer adventureId) {
        removeAll();
        setSizeFull();

        var adventure = adventureId == null ? new Adventure() : adventureRepository.findById(adventureId).orElse(null);
        if (adventure == null) {
            return;
        }

        add(buildEditor(adventure));
        if (adventureId != null) {
            add(buildCharacters(adventureId));
        }
    }

    private VerticalLayout buildEditor(Adventure adventure) {
        var title = new H2(adventure.getId() == null ? "New Adventure" : "Edit Adventure: " + adventure.getSlug());
        var form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("400px", 2)
        );

        var quests = questRepository.findAll();
        var quest = new ComboBox<Quest>("Quest");
        quest.setItemLabelGenerator(Quest::getName);
        quest.setItems(quests);
        quests.stream()
                .filter(item -> item.getId().equals(adventure.getQuestId()))
                .findFirst()
                .ifPresent(quest::setValue);
        form.add(quest);

        var slug = new TextField("Slug");
        slug.setValue(Objects.toString(adventure.getSlug(), ""));
        form.add(slug);

        var notes = new TextArea("Notes");
        notes.setHeight("150px");
        notes.setValue(Objects.toString(adventure.getNotes(), ""));
        form.add(notes, 2);

        var map = new TextField("Map");
        map.setValue(Objects.toString(adventure.getMap(), ""));
        form.add(map, 2);

        var save = new Button("Save", _ -> {
            quest.getOptionalValue().ifPresent(selected -> adventure.setQuestId(selected.getId()));
            adventure.setSlug(slug.getValue());
            adventure.setNotes(notes.getValue());
            adventure.setMap(map.getValue());

            var saved = adventureRepository.save(adventure);
            adventure.setId(saved.getId());
        });

        return new VerticalLayout(
                title,
                form,
                new HorizontalLayout(save)
        );
    }

    private VerticalLayout buildCharacters(Integer adventureId) {
        var header = new HorizontalLayout(
                new H3("Characters"),
                new Button("Add Character", VaadinIcon.PLUS.create())
        );
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);

        var grid = new Grid<AdventureCharacter>();
        grid.setSizeFull();
        grid.addColumn(AdventureCharacter::id).setHeader("ID").setSortable(true);
        grid.addColumn(AdventureCharacter::characterId).setHeader("Character ID").setSortable(true);
        grid.addColumn(AdventureCharacter::notes).setHeader("Notes").setSortable(true);
        grid.addColumn(AdventureCharacter::inParty).setHeader("In Party").setSortable(true);
        grid.addComponentColumn(character -> new TextField(character.name()))
                .setHeader("Character Name")
                .setAutoWidth(true);

        grid.addComponentColumn(character -> {
            var remove = new Button("Remove", VaadinIcon.TRASH.create());
            remove.addClickListener(_ -> {
                characterAdventureRepository.deleteById(character.id());
                grid.setItems(characterAdventureRepository.findCharactersByAdventureId(adventureId));
            });

            return remove;
        }).setHeader("Actions").setAutoWidth(true);

        grid.asSingleSelect().addValueChangeListener(event -> {
            if (event.getValue() != null) {
                getUI().ifPresent(ui -> ui.navigate("character/" + event.getValue().characterId()));
            }
        });
        grid.setItems(characterAdventureRepository.findCharactersByAdventureId(adventureId));

        return new VerticalLayout(header, grid);
    }

}
