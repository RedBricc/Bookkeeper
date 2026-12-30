package vallterra.wiki.adventure;

import org.apache.commons.lang3.StringUtils;
import vallterra.bookkeeper.backend.adventure.AdventureDetails;
import vallterra.wiki.notes.WikiMarkdown;
import vallterra.wiki.page.WikiContent;
import vallterra.wiki.page.WikiLink;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public record AdventureContent(
        AdventureDetails details,
        String description,
        String notes,
        String dmNotes,
        String completedAt,
        String locationMap,
        String locationLink,
        String contactLink,
        List<WikiLink> links
) implements WikiContent {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public static AdventureContent from(AdventureDetails details, WikiMarkdown wikiMarkdown) {
        var links = new ArrayList<WikiLink>();
        for (var member : details.party()) {
            if (StringUtils.isNotBlank(member.slug())) {
                links.add(WikiLink.profile(member.slug(), member.name()));
            }
        }

        var quest = details.quest();
        var contactLink = WikiLink.localPath(quest.getContactLink());
        if (StringUtils.isNotEmpty(quest.getContact())) {
            links.add(new WikiLink(contactLink, quest.getContact()));
        }

        var path = "/adventure/" + details.adventure().getSlug();

        return new AdventureContent(
                details,
                wikiMarkdown.render(quest.getDescription(), path),
                wikiMarkdown.render(details.adventure().getNotes(), path),
                wikiMarkdown.render(quest.getDmNotes(), path),
                quest.getCompletedAt() == null ? "" : DATE_TIME.format(quest.getCompletedAt()),
                details.adventure().getMap(),
                WikiLink.localPath(quest.getLocationLink()),
                contactLink,
                List.copyOf(links)
        );
    }

}
