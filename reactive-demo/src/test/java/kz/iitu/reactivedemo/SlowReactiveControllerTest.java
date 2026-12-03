package kz.iitu.reactivedemo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@WebFluxTest(SlowReactiveController.class)
class SlowReactiveControllerTest {

    @Autowired WebTestClient client;

    @Test
    void slowAnswersFromAReactorTimerThread() {
        client.get().uri("/slow").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.thread").value(t -> org.assertj.core.api.Assertions.assertThat((String) t).startsWith("parallel-"));
    }

    @Test
    void fixedRunsTheSleepOnBoundedElastic() {
        client.get().uri("/fixed").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.thread").value(t -> org.assertj.core.api.Assertions.assertThat((String) t).startsWith("boundedElastic-"));
    }
}
