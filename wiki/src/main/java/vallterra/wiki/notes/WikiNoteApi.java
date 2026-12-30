package vallterra.wiki.notes;

import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Strings;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import vallterra.wiki.page.WikiPages;
import vallterra.wiki.page.WikiViewType;
import vallterra.wiki.security.WikiSession;

import java.io.IOException;
import java.net.URI;

import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

@Slf4j
@Controller
@RequiredArgsConstructor
public class WikiNoteApi {

    @SuppressWarnings("UastIncorrectHttpHeaderInspection") // Version echoed by navigation.js when validating a note.
    public static final String NOTE_VERSION = "X-Wiki-Note-Version";
    @SuppressWarnings("UastIncorrectHttpHeaderInspection") // Identifies fragments for the current viewer and character.
    private static final String NAVIGATION = "X-Wiki-Navigation";
    private static final String EVENTS = "/navigation/events";

    private final WikiSession wikiSession;
    private final WikiNoteService wikiNoteService;
    private final WikiNavigationCache wikiNavigationCache;
    private final WikiPages wikiPages;

    @GetMapping(path = EVENTS, produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter events() throws IOException {
        return wikiNavigationCache.subscribe(wikiSession.identity(), wikiSession.cacheLifetime());
    }

    @ResponseBody
    @ExceptionHandler(IOException.class)
    public void disconnected(HttpServletRequest request, IOException error) throws IOException {
        if (!Strings.CS.equals(request.getRequestURI(), EVENTS)) {
            throw error;
        }

        // Closing a tab during a heartbeat can cause an async dispatch after the client is gone.
        log.debug("Navigation stream disconnected", error);
    }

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
        var navigation = wikiNavigationCache.get(wikiSession.identity());

        return page(navigation, wikiNoteService.read(navigation, WikiPages.HOME));
    }

    @Nullable
    @RequestMapping(path = "/notes/{*path}", method = {GET, POST})
    public ModelAndView note(@PathVariable String path, HttpServletRequest request, HttpServletResponse response) {
        var navigation = wikiNavigationCache.get(wikiSession.identity());
        var note = wikiNoteService.read(navigation, "/notes" + path);
        if (note.version() != null
                && HttpMethod.POST.matches(request.getMethod())
                && Strings.CS.equals(note.version(), request.getHeader(NOTE_VERSION))) {
            response.setStatus(HttpStatus.NO_CONTENT.value());

            return null;
        }

        response.setHeader(NAVIGATION, navigation.getVersion());
        if (note.version() != null) {
            response.setHeader(NOTE_VERSION, note.version());
        }

        return page(navigation, note);
    }

    private ModelAndView page(WikiNavigation navigation, WikiNote note) {
        return wikiPages.page(
                WikiViewType.NOTES,
                navigation.getViewer(),
                note
        ).addObject("navigationVersion", navigation.getVersion());
    }

}
