package kz.iitu.springlab.web;

import kz.iitu.springlab.author.AuthorNotFoundException;
import kz.iitu.springlab.book.BookNotFoundException;
import kz.iitu.springlab.review.DuplicateReviewException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

/** Lab 7: domain errors of the JSON API become RFC 9457 problem details. */
@RestControllerAdvice(annotations = RestController.class)
public class ApiExceptionHandler {

    @ExceptionHandler({BookNotFoundException.class, AuthorNotFoundException.class})
    ProblemDetail notFound(RuntimeException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problem.setTitle("Not found");
        problem.setType(URI.create("https://spring-lab-01/problems/not-found"));
        return problem;
    }

    @ExceptionHandler(DuplicateReviewException.class)
    ProblemDetail duplicateReview(DuplicateReviewException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        problem.setTitle("Duplicate review");
        problem.setType(URI.create("https://spring-lab-01/problems/duplicate-review"));
        return problem;
    }
}
