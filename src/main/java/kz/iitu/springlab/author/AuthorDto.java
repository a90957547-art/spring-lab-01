package kz.iitu.springlab.author;

public record AuthorDto(long id, String name, String country) {

    public static AuthorDto of(Author a) {
        return new AuthorDto(a.getId(), a.getName(), a.getCountry());
    }
}
