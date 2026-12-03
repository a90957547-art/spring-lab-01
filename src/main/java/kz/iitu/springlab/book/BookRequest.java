package kz.iitu.springlab.book;

import jakarta.validation.constraints.*;

/** What a client may send to create or replace a book. */
public record BookRequest(
        @NotBlank @Size(max = 200) String title,
        @NotNull Genre genre,
        @Min(1450) @Max(2100) int year,
        Long authorId) {
}
