package kz.iitu.springlab;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/** Starts the whole application against PostgreSQL in a container (lab 12). */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SpringLab01ApplicationTests {

    @Test
    void contextLoads() {
    }
}
