package kz.iitu.springlab.review;

public class DuplicateReviewException extends RuntimeException {

    public DuplicateReviewException(long bookId, String reader) {
        super("Reader '" + reader + "' has already reviewed book " + bookId);
    }
}
