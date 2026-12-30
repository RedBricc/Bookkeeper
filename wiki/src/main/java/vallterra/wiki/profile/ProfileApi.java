package vallterra.wiki.profile;

import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import vallterra.bookkeeper.backend.user.CharacterProfileService;
import vallterra.bookkeeper.backend.user.UpdateCharacterCommand;
import vallterra.bookkeeper.backend.user.UpdateCharacterNotesCommand;
import vallterra.wiki.WikiUpload;
import vallterra.wiki.page.WikiPages;
import vallterra.wiki.page.WikiViewType;
import vallterra.wiki.security.WikiSession;

import java.io.IOException;

import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

@Controller
@RequiredArgsConstructor
public class ProfileApi {

    private final WikiSession wikiSession;
    private final WikiPages wikiPages;
    private final CharacterProfileService characterProfileService;

    @RequestMapping(path = "/profile", method = {GET, POST})
    public ModelAndView profile(@RequestParam @Nullable String character) {
        return showProfile(WikiViewType.PROFILE, character);
    }

    @RequestMapping(path = "/profile/edit", method = {GET, POST})
    public ModelAndView edit(@RequestParam @Nullable String character) {
        return showProfile(WikiViewType.PROFILE_EDIT, character);
    }

    @PostMapping("/profile/update")
    public ModelAndView update(@ModelAttribute UpdateCharacterCommand command,
                               @RequestParam @Nullable MultipartFile image) throws IOException {
        characterProfileService.updateCharacter(
                wikiSession.viewer(),
                command,
                WikiUpload.read(image)
        );

        return showProfile(WikiViewType.PROFILE_UPDATE, command.slug());
    }

    @RequestMapping(path = "/user-notes", method = {GET, POST})
    public ModelAndView userNotes(@RequestParam @Nullable String character) {
        return showProfile(WikiViewType.USER_NOTES, character);
    }

    @PostMapping("/user-notes/update")
    public ModelAndView updateNotes(@ModelAttribute UpdateCharacterNotesCommand command) {
        characterProfileService.updateNotes(wikiSession.viewer(), command);

        return new ModelAndView(
                "update-result",
                "target",
                "user-notes-result"
        );
    }

    private ModelAndView showProfile(WikiViewType view, @Nullable String slug) {
        var viewer = wikiSession.viewer();
        var profile = characterProfileService.getProfile(viewer, slug);
        if (view == WikiViewType.PROFILE_EDIT) {
            viewer.requireOwner(profile.character());
        }

        var page = wikiPages.page(
                view,
                viewer,
                ProfileContent.from(profile)
        );
        if (view != WikiViewType.USER_NOTES) {
            page.addObject("portraitUrl", wikiPages.portraitUrl(profile.character().getImage()));
        }

        return page;
    }

}
