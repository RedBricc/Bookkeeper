package vallterra.bookkeeper.ui.view.quest;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.Route;
import jakarta.annotation.Nullable;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jooq.generated.tables.pojos.Adventure;
import org.jooq.generated.tables.pojos.Quest;
import vallterra.bookkeeper.backend.adventure.AdventureRepository;
import vallterra.bookkeeper.backend.quest.QuestRepository;
import vallterra.bookkeeper.ui.MainLayout;

import java.util.Objects;

@Route(value = "quest", layout = MainLayout.class)
@PermitAll
@RequiredArgsConstructor
public class QuestDetailView extends VerticalLayout implements HasUrlParameter<Integer> {

    private final QuestRepository questRepository;
    private final AdventureRepository adventureRepository;

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter @Nullable Integer questId) {
        removeAll();
        setSizeFull();

        var quest = questId == null ? new Quest() : questRepository.findById(questId).orElse(null);
        if (quest == null) {
            getUI().ifPresent(ui -> ui.navigate(QuestsView.class));
            return;
        }

        add(buildEditor(quest));
        if (questId != null) {
            add(buildAdventures(questId));
        }
    }

    private VerticalLayout buildEditor(Quest quest) {
        var title = new H2(quest.getId() == null ? "New Quest" : "Edit Quest: " + quest.getName());
        var binder = new Binder<Quest>();
        var form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("400px", 2)
        );

        var name = new TextField("Name");
        binder.forField(name)
                .bind(value -> Objects.toString(value.getName(), ""), Quest::setName);
        form.add(name);

        var location = new TextField("Location");
        binder.forField(location)
                .bind(value -> Objects.toString(value.getLocation(), ""), Quest::setLocation);
        form.add(location);

        var description = new TextArea("Description");
        description.setHeight("150px");
        binder.forField(description)
                .bind(value -> Objects.toString(value.getDescription(), ""), Quest::setDescription);
        form.add(description, 2);

        var dmNotes = new TextArea("DM Notes");
        dmNotes.setHeight("150px");
        binder.forField(dmNotes)
                .bind(value -> Objects.toString(value.getDmNotes(), ""), Quest::setDmNotes);
        form.add(dmNotes, 2);

        var points = new TextField("Points");
        binder.forField(points)
                .bind(value -> Objects.toString(value.getPoints(), ""), this::applyPoints);
        form.add(points);

        var contact = new TextField("Contact");
        binder.forField(contact)
                .bind(value -> Objects.toString(value.getContact(), ""), Quest::setContact);
        form.add(contact);

        var contactLink = new TextField("Contact Link");
        binder.forField(contactLink)
                .bind(value -> Objects.toString(value.getContactLink(), ""), Quest::setContactLink);
        form.add(contactLink);

        var difficulty = new TextField("Difficulty");
        binder.forField(difficulty)
                .bind(value -> Objects.toString(value.getDifficulty(), ""), Quest::setDifficulty);
        form.add(difficulty);

        var locationLink = new TextField("Location Link");
        binder.forField(locationLink)
                .bind(value -> Objects.toString(value.getLocationLink(), ""), Quest::setLocationLink);
        form.add(locationLink);

        binder.readBean(quest);

        var save = new Button("Save", _ -> {
            if (binder.writeBeanIfValid(quest)) {
                questRepository.save(quest);
                getUI().ifPresent(ui -> ui.navigate(QuestsView.class));
            }
        });
        var cancel = new Button("Cancel", _ -> getUI().ifPresent(ui -> ui.navigate(QuestsView.class)));

        return new VerticalLayout(
                title,
                form,
                new HorizontalLayout(save, cancel)
        );
    }

    private void applyPoints(Quest quest, String points) {
        if (StringUtils.isEmpty(points)) {
            return;
        }

        try {
            quest.setPoints(Integer.parseInt(points));
        } catch (NumberFormatException _) {
            // The editor preserves the previous points when the entered value is invalid.
        }
    }

    private VerticalLayout buildAdventures(Integer questId) {
        var header = new HorizontalLayout(
                new H3("Adventures"),
                new Button("New Adventure", VaadinIcon.PLUS.create())
        );
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);

        var grid = new Grid<Adventure>();
        grid.setSizeFull();
        grid.addColumn(Adventure::getId)
                .setHeader("ID")
                .setWidth("90px")
                .setFlexGrow(0);
        grid.addColumn(Adventure::getSlug).setHeader("Slug");
        grid.addColumn(Adventure::getCreatedAt).setHeader("Created At");
        grid.addColumn(Adventure::getUpdatedAt).setHeader("Updated At");
        grid.setItems(adventureRepository.findByQuestId(questId));

        grid.asSingleSelect().addValueChangeListener(event -> {
            if (event.getValue() != null) {
                getUI().ifPresent(ui -> ui.navigate("adventure/" + event.getValue().getId()));
            }
        });

        return new VerticalLayout(header, grid);
    }

}
