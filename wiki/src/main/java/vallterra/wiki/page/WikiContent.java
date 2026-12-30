package vallterra.wiki.page;

import java.util.List;

public interface WikiContent {

    default List<WikiLink> links() {
        return List.of();
    }

}
