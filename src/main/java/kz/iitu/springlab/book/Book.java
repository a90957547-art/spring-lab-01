package kz.iitu.springlab.book;

import jakarta.persistence.*;
import kz.iitu.springlab.author.Author;

@Entity
@Table(name = "book")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Genre genre;

    @Column(name = "year", nullable = false)
    private int year;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private Author author;

    @Column(nullable = false)
    private boolean available = true;

    protected Book() {
    }

    public Book(String title, Genre genre, int year, Author author) {
        this.title = title;
        this.genre = genre;
        this.year = year;
        this.author = author;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Genre getGenre() { return genre; }
    public int getYear() { return year; }
    public Author getAuthor() { return author; }
    public boolean isAvailable() { return available; }

    public void update(String title, Genre genre, int year, Author author) {
        this.title = title;
        this.genre = genre;
        this.year = year;
        this.author = author;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
