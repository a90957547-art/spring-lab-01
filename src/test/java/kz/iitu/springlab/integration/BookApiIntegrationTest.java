package kz.iitu.springlab.integration;

import com.jayway.jsonpath.JsonPath;
import kz.iitu.springlab.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lab 12, task 4: the whole application on a random port, over real HTTP, against PostgreSQL 17 in a
 * container (TestcontainersConfiguration, @ServiceConnection). Flyway migrates the empty database first.
 * Security of lab 10 is on: the test authenticates with HTTP Basic and sends the CSRF token, as a real
 * client must - it reads the token from a form page in the same session.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class BookApiIntegrationTest {

    static final String ADMIN = "Basic " + Base64.getEncoder().encodeToString("admin:admin123".getBytes(StandardCharsets.UTF_8));

    @Value("${local.server.port}") int port;

    final HttpClient http = HttpClient.newHttpClient();

    @Test
    void createsThenReadsBackABook() throws Exception {
        // 1. a form page gives us a session and the CSRF token stored in it
        HttpResponse<String> page = http.send(request("/books/new").GET().build(), HttpResponse.BodyHandlers.ofString());
        assertThat(page.statusCode()).isEqualTo(200);
        String session = page.headers().firstValue("Set-Cookie").orElseThrow().split(";")[0];
        Matcher token = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"").matcher(page.body());
        assertThat(token.find()).isTrue();

        // 2. POST with credentials, session and token
        HttpResponse<String> created = http.send(request("/api/books")
                .header("Content-Type", "application/json")
                .header("Cookie", session)
                .header("X-CSRF-TOKEN", token.group(1))
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"title\":\"Dune (Testcontainers)\",\"genre\":\"SCIENCE_FICTION\",\"year\":1965,\"authorId\":1}"))
                .build(), HttpResponse.BodyHandlers.ofString());
        assertThat(created.statusCode()).isEqualTo(201);
        assertThat(created.headers().firstValue("Location")).isPresent();

        // 3. read it back from the list
        HttpResponse<String> list = http.send(request("/api/books").GET().build(), HttpResponse.BodyHandlers.ofString());
        assertThat(list.statusCode()).isEqualTo(200);
        List<String> titles = JsonPath.read(list.body(), "$[*].title");
        assertThat(titles).contains("Dune (Testcontainers)", "The Path of Abai");   // ours, and the V2 seed
    }

    @Test
    void thePostWithoutTheTokenIsRefused() throws Exception {
        HttpResponse<String> forged = http.send(request("/api/books")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"title\":\"Forged\",\"genre\":\"NOVEL\",\"year\":2020}"))
                .build(), HttpResponse.BodyHandlers.ofString());
        assertThat(forged.statusCode()).isEqualTo(403);
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).header("Authorization", ADMIN);
    }
}
