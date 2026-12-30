package vallterra.bookkeeper.backend.image;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WikiImageType {

    PORTRAIT("profile_image"),
    ADVENTURE_MAP("adventure_maps");

    private final String folder;

    public String url(String filename) {
        return "/assets/uploaded/" + folder + "/" + filename;
    }

}
