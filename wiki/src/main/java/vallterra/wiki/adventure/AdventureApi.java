package vallterra.wiki.adventure;

import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import vallterra.bookkeeper.backend.adventure.AdventureService;
import vallterra.bookkeeper.backend.adventure.UpdateAdventureCommand;
import vallterra.bookkeeper.backend.adventure.UpdateAdventureNotesCommand;
import vallterra.wiki.WikiUpload;
import vallterra.wiki.notes.WikiMarkdown;
import vallterra.wiki.page.WikiPages;
import vallterra.wiki.page.WikiViewType;
import vallterra.wiki.security.WikiSession;

import java.io.IOException;

import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

@Controller
@RequestMapping("/adventure")
@RequiredArgsConstructor
public class AdventureApi {

    private final AdventureService adventureService;
    private final WikiSession wikiSession;
    private final WikiPages wikiPages;
    private final WikiMarkdown wikiMarkdown;

    @RequestMapping(path = "/{slug}", method = {GET, POST})
    public ModelAndView adventure(@PathVariable String slug) {
        return showAdventure(slug, WikiViewType.ADVENTURE);
    }

    @PostMapping("/edit")
    public ModelAndView edit(@RequestParam String slug) {
        return showAdventure(slug, WikiViewType.ADVENTURE_EDIT);
    }

    @PostMapping("/update")
    public ModelAndView update(@ModelAttribute UpdateAdventureCommand command,
                               @RequestParam @Nullable MultipartFile map) throws IOException {
        adventureService.updateAdventure(
                wikiSession.viewer(),
                command,
                WikiUpload.read(map)
        );

        return showAdventure(command.slug(), WikiViewType.ADVENTURE);
    }

    @PostMapping("/user-notes/update")
    public ModelAndView updateNotes(@ModelAttribute UpdateAdventureNotesCommand command) {
        adventureService.updateNotes(wikiSession.viewer(), command);

        return new ModelAndView(
                "update-result",
                "target",
                "submit-result-" + command.characterAdventureId()
        );
    }

    private ModelAndView showAdventure(String slug, WikiViewType view) {
        var viewer = wikiSession.viewer();
        var details = adventureService.getAdventure(
                viewer,
                slug,
                view == WikiViewType.ADVENTURE_EDIT
        );

        return wikiPages.page(
                view,
                viewer,
                AdventureContent.from(details, wikiMarkdown)
        );
    }

}
