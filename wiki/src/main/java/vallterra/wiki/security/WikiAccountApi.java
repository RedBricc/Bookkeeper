package vallterra.wiki.security;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import vallterra.bookkeeper.backend.user.UpdateWikiPreferencesCommand;
import vallterra.bookkeeper.backend.user.WikiUserService;
import vallterra.wiki.page.WikiPages;
import vallterra.wiki.page.WikiViewType;

import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

@Controller
@RequiredArgsConstructor
public class WikiAccountApi {

    private final WikiSession wikiSession;
    private final WikiPages wikiPages;
    private final WikiUserService wikiUserService;

    @GetMapping("/login")
    public ModelAndView login() {
        return wikiPages.page(
                WikiViewType.LOGIN,
                wikiSession.viewer(),
                null
        );
    }

    @RequestMapping(path = "/select-character", method = {GET, POST})
    public ModelAndView characters() {
        return wikiPages.page(
                WikiViewType.SELECT_CHARACTER,
                wikiSession.viewer(),
                null
        );
    }

    @PostMapping("/profile/select-character")
    public void selectCharacter(@RequestParam Integer characterId, HttpServletResponse response) {
        wikiSession.selectCharacter(characterId);
        response.setHeader(WikiPages.HX_REDIRECT, WikiPages.HOME);
    }

    @GetMapping("/profile-widget")
    public ModelAndView profileWidget() {
        return new ModelAndView(
                "profile-widget",
                "viewer",
                wikiSession.viewer()
        );
    }

    @RequestMapping(path = "/settings", method = {GET, POST})
    public ModelAndView settings() {
        var viewer = wikiSession.viewer();
        wikiUserService.checkSettingsAccess(viewer.account());

        return wikiPages.page(
                WikiViewType.SETTINGS,
                viewer,
                null
        );
    }

    @PostMapping("/settings/update")
    public ModelAndView updatePreferences(@RequestParam(defaultValue = "false") boolean prefersDark,
                                          @RequestParam(defaultValue = "false") boolean prefersLarge) {
        var command = new UpdateWikiPreferencesCommand(prefersDark, prefersLarge);
        wikiUserService.updatePreferences(wikiSession.viewer().account(), command);

        return new ModelAndView(
                "preferences",
                "viewer",
                wikiSession.viewer()
        );
    }

}
