package kz.iitu.springlab.author;

public class AuthorNotFoundException extends RuntimeException {

    public AuthorNotFoundException(long id) {
        super("Author " + id + " does not exist");
    }
}
