package vallterra.bookkeeper.backend.image;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vallterra.bookkeeper.backend.image.impl.WikiImageServiceImpl;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WikiImageServiceTest {

    @TempDir
    private Path uploads;

    private WikiImageService wikiImageService;
    private byte[] portrait;

    @BeforeEach
    void setUp() throws IOException {
        var properties = new WikiImageProperties();
        properties.setUploads(uploads);
        wikiImageService = new WikiImageServiceImpl(properties);

        var image = new BufferedImage(
                2,
                2,
                BufferedImage.TYPE_INT_RGB
        );
        var output = new ByteArrayOutputStream();
        ImageIO.write(
                image,
                "png",
                output
        );
        portrait = output.toByteArray();
    }

    @Test
    void repeatedUploadsShareOneCompleteFile() throws IOException {
        var filename = savePortrait();
        var directory = uploads.resolve(WikiImageType.PORTRAIT.getFolder());
        var file = directory.resolve(filename);
        assertThat(savePortrait()).isEqualTo(filename);
        assertThat(wikiImageService.find(WikiImageType.PORTRAIT.getFolder(), filename)).contains(file);
        assertThat(Files.readAllBytes(file)).isEqualTo(portrait);

        try (var files = Files.list(directory)) {
            assertThat(files).containsExactly(file);
        }
    }

    @Test
    void refusesAnOccupiedDestinationAndCleansUpTemporaryFiles() throws IOException {
        var filename = savePortrait();
        var directory = uploads.resolve(WikiImageType.PORTRAIT.getFolder());
        var destination = directory.resolve(filename);
        Files.delete(destination);
        Files.createDirectory(destination);

        assertThatThrownBy(this::savePortrait).isInstanceOf(UncheckedIOException.class);
        assertThat(wikiImageService.find(WikiImageType.PORTRAIT.getFolder(), filename)).isEmpty();
        try (var files = Files.list(directory)) {
            assertThat(files).containsExactly(destination);
        }
    }

    private String savePortrait() {
        return wikiImageService.save(
                WikiImageType.PORTRAIT,
                "Aria",
                portrait
        );
    }

}
