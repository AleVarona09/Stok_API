package com.stock_api.stok_api;

import com.stock_api.stok_api.category.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

class ProductApiTest extends IntegrationTestBase {

    @Autowired
    WebApplicationContext ctx;
    @Autowired
    CategoryRepository categories;
    MockMvc mvc;
    Long categoryId;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(ctx).apply(springSecurity()).build();
        categoryId = categories.findByNameIgnoreCase("Grocery").orElseThrow().getId();
    }

    private static RequestPostProcessor as(String role) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private String productJson(String sku) {
        return """
            {"sku":"%s","name":"Test","description":"d","price":10.50,
             "stock":5,"minStock":1,"categoryId":%d}""".formatted(sku, categoryId);
    }

    private static String newSku() { return "T-" + UUID.randomUUID().toString().substring(0, 12); }

    private void create(String sku, String role) throws Exception {
        mvc.perform(post("/api/products").with(as(role))
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON)).content(productJson(sku)))
                .andExpect(status().isCreated());
    }

    @Test
    void sinTokenDevuelve401() throws Exception {
        mvc.perform(get("/api/products")).andExpect(status().isUnauthorized());
    }

    @Test
    void userPuedeListar() throws Exception {
        mvc.perform(get("/api/products").with(as("USER"))).andExpect(status().isOk());
    }

    @Test
    void userNoPuedeCrear403() throws Exception {
        mvc.perform(post("/api/products").with(as("USER"))
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON)).content(productJson(newSku())))
                .andExpect(status().isForbidden());
    }

    @Test
    void userNoPuedeBorrar403() throws Exception {
        mvc.perform(delete("/api/products/CUALQUIERA").with(as("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCrea201() throws Exception {
        create(newSku(), "MANAGER");
    }

    @Test
    void skuDuplicadoEnMinusculasDevuelve409() throws Exception {
        String sku = newSku();
        create(sku, "ADMIN");
        mvc.perform(post("/api/products").with(as("ADMIN"))
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON)).content(productJson(sku.toLowerCase())))
                .andExpect(status().isConflict());
    }

    @Test
    void busquedaConRangoInvalidoDevuelve400() throws Exception {
        mvc.perform(get("/api/products/search").with(as("USER"))
                        .param("minPrice", "10").param("maxPrice", "5"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateConVersionVieja409() throws Exception {
        String sku = newSku();
        create(sku, "ADMIN");
        mvc.perform(put("/api/products/" + sku.toLowerCase()).with(as("ADMIN"))
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content("""
                    {"name":"X","price":9.99,"stock":1,"minStock":0,
                     "categoryId":%d,"version":999}""".formatted(categoryId)))
                .andExpect(status().isConflict());
    }

    @Test
    void deletePorSkuEnMinusculasDevuelve204YLuegoNoExiste() throws Exception {
        String sku = newSku();
        create(sku, "ADMIN");
        mvc.perform(delete("/api/products/" + sku.toLowerCase()).with(as("ADMIN")))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/products/sku/" + sku).with(as("USER")))
                .andExpect(status().isNotFound());
    }
}
