package vallterra.bookkeeper.ui.component;

import jakarta.annotation.Nullable;

import java.util.Objects;

public class VallterraExternalLink extends ExternalLink {

    public VallterraExternalLink(@Nullable String path, String prefix) {
        super(Objects.toString(path, ""), "https://vallterra.wiki" + prefix);
    }

}
