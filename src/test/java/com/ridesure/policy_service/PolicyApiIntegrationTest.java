package com.ridesure.policy_service;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.TimeZone;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PolicyApiIntegrationTest {

    static {
        // main() isn't run in tests, so set the timezone here too
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
    }

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired
    MockMvc mockMvc;

    // Replaces the real BillingClient so the test doesn't need billing-service running
    @MockitoBean
    BillingClient billingClient;

    private String quoteJson() {
        return """
                {
                  "customerName": "Ravi Patil",
                  "vehicleRegistration": "KA22AB1234",
                  "vehicleValue": 80000,
                  "startDate": "%s"
                }
                """.formatted(LocalDate.now().plusDays(10));
    }

    private String createQuoteAndReturnId() throws Exception {
        String body = mockMvc.perform(post("/api/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(quoteJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("QUOTED"))
                .andExpect(jsonPath("$.premium").value(2400.00))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    @Test
    void activatingTwiceReturnsConflict() throws Exception {
        String id = createQuoteAndReturnId();

        mockMvc.perform(post("/api/policies/" + id + "/activate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(post("/api/policies/" + id + "/activate"))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidRequestReturnsBadRequestWithFieldNames() throws Exception {
        String bad = """
                { "customerName": "", "vehicleRegistration": "KA22AB1234",
                  "vehicleValue": -5, "startDate": "%s" }
                """.formatted(LocalDate.now().plusDays(10));

        mockMvc.perform(post("/api/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bad))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("customerName")));
    }
}