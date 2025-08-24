package pe.seek.owaspsecurity.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProductSecurityMvcTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    private String getToken(String username, String password) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        String resp = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(resp);
        return json.get("token").asText();
    }

    @Test
    @DisplayName("GET /api/products sin auth => 401")
    void getProductsWithoutAuthShouldBe401() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/products con USER => 200")
    void getProductsWithUserShouldBe200() throws Exception {
        String token = getToken("user", "user123");
        mockMvc.perform(get("/api/products").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("POST /api/products con USER => 403")
    void postProductWithUserShouldBe403() throws Exception {
        String token = getToken("user", "user123");
        String body = "{\"name\":\"Nuevo\",\"description\":\"Desc\",\"price\":100.00}";
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/products con ADMIN => 201")
    void postProductWithAdminShouldBe201() throws Exception {
        String token = getToken("admin", "admin123");
        String body = "{\"name\":\"Silla\",\"description\":\"Ergonómica\",\"price\":350.00}";
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.containsString("/api/products/")));
    }

    @Test
    @DisplayName("DELETE /api/products/1 con ADMIN => 204")
    void deleteProductWithAdminShouldBe204() throws Exception {
        String token = getToken("admin", "admin123");
        mockMvc.perform(delete("/api/products/1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/products validación => 400")
    void postProductValidationShouldBe400() throws Exception {
        String token = getToken("admin", "admin123");
        String invalidBody = "{\"name\":\"\",\"description\":\"Muy largo \",\"price\":-5}";
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }
}
