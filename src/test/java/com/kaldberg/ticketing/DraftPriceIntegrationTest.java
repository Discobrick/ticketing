package com.kaldberg.ticketing;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DraftPriceIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void postDraftPrice_returnsExpectedAcceptanceResult() throws Exception {
        String body = """
                {
                  "route": "Vilnius, Lithuania",
                  "passengers": [
                    { "type": "ADULT", "luggage": ["bag-1", "bag-2"] },
                    { "type": "CHILD", "luggage": ["bag-1"] }
                  ]
                }
                """;

        mockMvc.perform(post("/api/draft-price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grandTotal").value(29.04))
                .andExpect(jsonPath("$.items[0].total").value(12.10))
                .andExpect(jsonPath("$.items[1].total").value(7.26))
                .andExpect(jsonPath("$.items[2].total").value(6.05))
                .andExpect(jsonPath("$.items[3].total").value(3.63));
    }

    @Test
    void postDraftPrice_missingPassengers_shouldReturnBadRequest() throws Exception {
        String body = """
                {
                  "route": "Vilnius, Lithuania"
                }
                """;
        mockMvc.perform(post("/api/draft-price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void postDraftPrice_invalidLuggageType_shouldReturnBadRequest() throws Exception {
        String body = """
                {
                  "route": "Vilnius, Lithuania",
                  "passengers": [
                    { "type": "ADULT", "luggage": 2 }
                  ]
                }
                """;
        mockMvc.perform(post("/api/draft-price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is4xxClientError());
    }
}
