package vallterra.bookkeeper.backend.user;

import org.springframework.security.access.AccessDeniedException;

public class WikiAdminRequiredException extends AccessDeniedException {

    public WikiAdminRequiredException() {
        super("Only a wiki administrator can edit an adventure.");
    }

}
