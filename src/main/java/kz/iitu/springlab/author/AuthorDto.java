package kz.iitu.springlab.author;

import java.io.Serial;
import java.io.Serializable;

/**
 * What the API returns for an author and what goes into the Redis cache - a DTO, never the Author entity.
 * Redis's default serialiser is Java serialisation, so the record implements Serializable.
 */
public record AuthorDto(long id, String name, String country) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public static AuthorDto of(Author a) {
        return new AuthorDto(a.getId(), a.getName(), a.getCountry());
    }
}
