package dev.luhwani.exchangerateapi.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HomeController.class)
@TestPropertySource(properties = {
        "app.api.base-url=/api/v1/exchange-rate"
})
class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnApiLinks() throws Exception {

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                // Adjust "data" if your ApiResponse uses another field name
                .andExpect(jsonPath("$.data.apiLinks[0].rel").value("rates"))
                .andExpect(jsonPath("$.data.apiLinks[0].href")
                        .value("/api/v1/exchange-rate"))
                .andExpect(jsonPath("$.data.apiLinks[0].action")
                        .value("GET"))
                .andExpect(jsonPath("$.data.apiLinks[0].params")
                        .value("currency (optional, default: NGN)"));
    }
}