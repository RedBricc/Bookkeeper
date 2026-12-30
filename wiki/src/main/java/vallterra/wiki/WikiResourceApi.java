package vallterra.wiki;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import vallterra.bookkeeper.backend.image.WikiImageService;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class WikiResourceApi {

    private final WikiImageService wikiImageService;
    private final String version = UUID.randomUUID().toString();

    @GetMapping("/assets/uploaded/{folder}/{file}")
    public ResponseEntity<Resource> image(@PathVariable String folder, @PathVariable String file) {
        var path = wikiImageService.find(folder, file);
        if (path.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        var image = new FileSystemResource(path.get());

        return ResponseEntity.ok()
                .contentType(MediaTypeFactory.getMediaType(image).orElse(MediaType.APPLICATION_OCTET_STREAM))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
                .body(image);
    }

    @GetMapping("/version")
    public String version() {
        return version;
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public Resource robots() {
        return new ClassPathResource("wiki/assets/robots.txt");
    }

    @GetMapping(value = "/favicon.ico", produces = "image/webp")
    public ResponseEntity<Resource> favicon() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofDays(28)).cachePublic())
                .body(new ClassPathResource("wiki/assets/static/logo_64.webp"));
    }

}
