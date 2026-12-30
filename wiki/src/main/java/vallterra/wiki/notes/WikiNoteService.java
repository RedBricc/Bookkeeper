package vallterra.wiki.notes;

import vallterra.bookkeeper.backend.user.WikiAccount;

public interface WikiNoteService {

    WikiNote read(WikiAccount account, String path);

}
