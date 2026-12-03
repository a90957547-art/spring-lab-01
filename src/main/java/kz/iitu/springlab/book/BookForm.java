package kz.iitu.springlab.book;

import jakarta.validation.constraints.*;

/** Mutable form-backing bean for the HTML form; converted to the immutable BookRequest. */
public class BookForm {

    @NotBlank @Size(max = 200)
    private String title;
    @NotNull
    private Genre genre;
    @Min(1450) @Max(2100)
    private int year = 2024;
    private Long authorId;

    public BookRequest toRequest() {
        return new BookRequest(title, genre, year, authorId);
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Genre getGenre() { return genre; }
    public void setGenre(Genre genre) { this.genre = genre; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }
}
