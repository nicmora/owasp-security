package pe.seek.owaspsecurity.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProductSecurityMvcTests {

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/products sin auth => 401")
    void getProductsWithoutAuthShouldBe401() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/products con USER => 200")
    void getProductsWithUserShouldBe200() throws Exception {
        mockMvc.perform(get("/api/products").with(httpBasic("user", "user123")))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("POST /api/products con USER => 403")
    void postProductWithUserShouldBe403() throws Exception {
        String body = "{\"name\":\"Nuevo\",\"description\":\"Desc\",\"price\":100.00}";
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .with(httpBasic("user", "user123"))
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/products sin CSRF con ADMIN => 403")
    void postProductWithoutCsrfShouldBe403() throws Exception {
        String body = "{\"name\":\"Nuevo\",\"description\":\"Desc\",\"price\":100.00}";
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/products con ADMIN y CSRF => 201")
    void postProductWithAdminAndCsrfShouldBe201() throws Exception {
        String body = "{\"name\":\"Silla\",\"description\":\"Ergonómica\",\"price\":350.00}";
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .with(httpBasic("admin", "admin123"))
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.containsString("/api/products/")));
    }

    @Test
    @DisplayName("DELETE /api/products/1 con ADMIN y CSRF => 204")
    void deleteProductWithAdminAndCsrfShouldBe204() throws Exception {
        mockMvc.perform(delete("/api/products/1")
                        .with(httpBasic("admin", "admin123"))
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/products validación => 400")
    void postProductValidationShouldBe400() throws Exception {
        String invalidBody = "{\"name\":\"\",\"description\":\"Muy largo \",\"price\":-5}";
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody)
                        .with(httpBasic("admin", "admin123"))
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }
}

