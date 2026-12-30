package vallterra.wiki;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import vallterra.bookkeeper.backend.image.InvalidWikiImageException;
import vallterra.bookkeeper.backend.user.WikiAdminRequiredException;

import java.util.NoSuchElementException;

@Slf4j
@RestControllerAdvice
public class WikiExceptionHandler {

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(WikiAdminRequiredException.class)
    public void adminRequired(WikiAdminRequiredException error) {
        log.warn("Adventure administration denied", error);
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NoSuchElementException.class)
    public void missing(NoSuchElementException error) {
        log.warn("Wiki resource not found", error);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({InvalidWikiImageException.class, ConstraintViolationException.class})
    public void invalidInput(RuntimeException error) {
        log.warn("Invalid wiki form", error);
    }

}
