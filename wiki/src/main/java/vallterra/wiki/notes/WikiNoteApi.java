package vallterra.wiki.notes;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import vallterra.wiki.page.WikiPages;
import vallterra.wiki.page.WikiViewType;
import vallterra.wiki.security.WikiSession;

import java.net.URI;

import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

@Controller
@RequiredArgsConstructor
public class WikiNoteApi {

    private final WikiSession wikiSession;
    private final WikiNoteService wikiNoteService;
    private final WikiPages wikiPages;

    @GetMapping("/")
    public ResponseEntity<Void> home() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(WikiPages.HX_REPLACE_URL, WikiPages.HOME)
                .location(URI.create(WikiPages.HOME))
                .build();
    }

    @PostMapping("/")
    public ModelAndView homeFragment(HttpServletResponse response) {
        response.setHeader(WikiPages.HX_REPLACE_URL, WikiPages.HOME);

        return showNote(WikiPages.HOME);
    }

    @RequestMapping(path = "/notes/{*path}", method = {GET, POST})
    public ModelAndView note(@PathVariable String path) {
        return showNote("/notes" + path);
    }

    private ModelAndView showNote(String path) {
        var viewer = wikiSession.viewer();
        var note = wikiNoteService.read(viewer.account(), path);

        return wikiPages.page(
                WikiViewType.NOTES,
                viewer,
                note
        );
    }

}
