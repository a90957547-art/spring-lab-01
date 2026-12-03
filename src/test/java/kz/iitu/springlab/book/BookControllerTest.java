package kz.iitu.springlab.book;

import kz.iitu.springlab.audit.AuditLogWriter;
import kz.iitu.springlab.security.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Lab 12, task 2: the web layer only - BookRestController, ApiExceptionHandler and the real security chain
 * of lab 10 (imported, not switched off). The service is a Mockito mock.
 */
@WebMvcTest(BookRestController.class)
@Import(SecurityConfiguration.class)
class BookControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean BookService service;
    @MockitoBean AuditLogWriter audit;   // lab 13: the controller hands the audit row to it

    @Test
    @WithMockUser(roles = "USER")
    void anExistingBookIs200WithItsTitle() throws Exception {
        given(service.byId(1L)).willReturn(new BookResponse(1L, "Dune", Genre.SCIENCE_FICTION, 1965, "Frank Herbert", true));

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dune"))
                .andExpect(jsonPath("$.author").value("Frank Herbert"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void aMissingBookIs404WithAProblemDetail() throws Exception {
        given(service.byId(7L)).willThrow(new BookNotFoundException(7L));

        mockMvc.perform(get("/api/books/7"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not found"))
                .andExpect(jsonPath("$.detail").value("Book 7 does not exist"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void anInvalidBodyIs400AndNeverReachesTheService() throws Exception {
        mockMvc.perform(post("/api/books").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"year\":3000}"))
                .andExpect(status().isBadRequest());

        verify(service, never()).create(any());
    }

    @Test
    void anAnonymousRequestIsRefusedBeforeTheController() throws Exception {
        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isUnauthorized());
    }
}
