package vallterra.wiki.notes;

import vallterra.wiki.security.WikiIdentity;

public interface WikiNoteService {

    WikiNavigation navigation(WikiIdentity identity);

    WikiNote read(WikiNavigation navigation, String path);

}
