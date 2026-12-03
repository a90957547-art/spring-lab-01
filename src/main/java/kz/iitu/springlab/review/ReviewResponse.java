package kz.iitu.springlab.review;

import java.time.Instant;

public record ReviewResponse(long id, long bookId, String reader, int rating, String comment, Instant createdAt) {

    public static ReviewResponse of(Review r) {
        return new ReviewResponse(r.getId(), r.getBook().getId(), r.getReader(), r.getRating(), r.getComment(),
                r.getCreatedAt());
    }
}
