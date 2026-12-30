package vallterra.wiki.profile;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.util.UriUtils;
import vallterra.bookkeeper.backend.user.CharacterProfile;
import vallterra.wiki.page.WikiContent;
import vallterra.wiki.page.WikiLink;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public record ProfileContent(
        CharacterProfile profile,
        List<WikiLink> links
) implements WikiContent {

    public static ProfileContent from(CharacterProfile profile) {
        var links = new ArrayList<WikiLink>();
        links.add(new WikiLink("/rewards", "Rewards"));
        if (profile.canEdit()) {
            var character = profile.character();
            var slug = StringUtils.defaultString(character.getSlug());
            var url = "/user-notes?character=" + UriUtils.encode(slug, StandardCharsets.UTF_8);
            links.add(new WikiLink(url, character.getName() + "'s Notes"));
        }

        for (var activity : profile.activity()) {
            var url = "/adventure/" + UriUtils.encodePathSegment(activity.slug(), StandardCharsets.UTF_8);
            links.add(new WikiLink(url, activity.questName()));
        }

        return new ProfileContent(profile, List.copyOf(links));
    }

}
