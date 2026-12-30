package vallterra.bookkeeper.backend.image.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.Strings;
import org.springframework.stereotype.Service;
import vallterra.bookkeeper.backend.image.InvalidWikiImageException;
import vallterra.bookkeeper.backend.image.WikiImageProperties;
import vallterra.bookkeeper.backend.image.WikiImageService;
import vallterra.bookkeeper.backend.image.WikiImageType;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

@Service
@RequiredArgsConstructor
public class WikiImageServiceImpl implements WikiImageService {

    private static final Pattern FILE = Pattern.compile("[\\p{L}\\p{N}_.-]+-[a-f0-9]{64}\\.(?:jpe?g|png|gif|webp|bmp)", Pattern.CASE_INSENSITIVE);

    private final WikiImageProperties wikiImageProperties;

    @Override
    public String save(WikiImageType type, String slug, byte[] content) {
        var prefix = slug.replaceAll("[^\\p{L}\\p{N}_.-]", "_");
        var filename = prefix + "-" + DigestUtils.sha256Hex(content) + "." + extension(content);
        var directory = wikiImageProperties.getUploads().resolve(type.getFolder());
        var destination = directory.resolve(filename);
        try {
            Files.createDirectories(directory);
            if (!Files.isRegularFile(destination, LinkOption.NOFOLLOW_LINKS) || Files.size(destination) != content.length) {
                publishImage(destination, content);
            }
        } catch (IOException error) {
            throw new UncheckedIOException("Could not save " + type, error);
        }

        return filename;
    }

    // An immutable URL must never serve a partial upload.
    private void publishImage(Path destination, byte[] content) throws IOException {
        var temporary = Files.createTempFile(
                destination.getParent(),
                ".upload-",
                ".tmp"
        );
        try {
            Files.write(temporary, content);
            Files.move(
                    temporary,
                    destination,
                    StandardCopyOption.ATOMIC_MOVE
            );
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    @Override
    public Optional<Path> find(String folder, String filename) {
        if (!FILE.matcher(filename).matches()) {
            return Optional.empty();
        }

        return Arrays.stream(WikiImageType.values())
                .filter(type -> Strings.CS.equals(type.getFolder(), folder))
                .map(type -> wikiImageProperties.getUploads().resolve(type.getFolder()).resolve(filename))
                .filter(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
                .findFirst();
    }

    private String extension(byte[] content) {
        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(content))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new InvalidWikiImageException("Choose a supported image.");
            }

            var reader = readers.next();
            try {
                reader.setInput(input);
                if (reader.getWidth(0) <= 0 || reader.getHeight(0) <= 0) {
                    throw new InvalidWikiImageException("Choose an image with valid dimensions.");
                }

                var format = reader.getFormatName().toLowerCase(Locale.ROOT);

                return switch (format) {
                    case "jpeg", "jpg" -> "jpg";
                    case "png", "gif", "webp", "bmp" -> format;
                    default -> throw new InvalidWikiImageException("Choose a JPEG, PNG, GIF, WebP or BMP image.");
                };
            } finally {
                reader.dispose();
            }
        } catch (IOException error) {
            throw new InvalidWikiImageException("Cannot read the image.", error);
        }
    }

}
