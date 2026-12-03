package kz.iitu.springlab.book;

public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(long id) {
        super("Book " + id + " does not exist");
    }
}
