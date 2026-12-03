package kz.iitu.springlab.book;

public record BookResponse(long id, String title, Genre genre, int year, String author, boolean available) {

    public static BookResponse of(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getGenre(), b.getYear(),
                b.getAuthor() == null ? null : b.getAuthor().getName(), b.isAvailable());
    }
}
