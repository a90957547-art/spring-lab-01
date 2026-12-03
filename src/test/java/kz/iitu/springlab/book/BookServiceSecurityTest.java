package kz.iitu.springlab.book;

import kz.iitu.springlab.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Lab 10, task 3.2: the rule travels with the method. These calls do not go through any URL - exactly the
 * case a URL rule would miss (another controller, a scheduled job, a message listener calling the service).
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class BookServiceSecurityTest {

    @Autowired BookService service;

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void anOrdinaryUserCannotDeleteEvenWithoutAnyUrl() {
        assertThatThrownBy(() -> service.delete(6L)).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void nobodyLoggedInCannotDeleteEither() {
        assertThatThrownBy(() -> service.delete(6L))
                .isInstanceOf(org.springframework.security.authentication.AuthenticationCredentialsNotFoundException.class);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void anAdministratorPassesTheRuleAndReachesTheMethod() {
        // id 999 does not exist: getting BookNotFoundException proves the method body ran
        assertThatThrownBy(() -> service.delete(999L)).isInstanceOf(BookNotFoundException.class);
    }
}
