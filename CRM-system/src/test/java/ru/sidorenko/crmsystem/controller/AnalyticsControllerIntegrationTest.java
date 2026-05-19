package ru.sidorenko.crmsystem.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.sidorenko.crmsystem.dto.seller.SellerCreateDto;
import ru.sidorenko.crmsystem.repository.SellerRepository;
import ru.sidorenko.crmsystem.repository.TransactionRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AnalyticsControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void cleanDatabase() {
        transactionRepository.deleteAll();
        sellerRepository.deleteAll();
    }

    @Test
    void mostProductiveSellerTest() throws Exception {
        Long ivanId = createSeller("Иван", "ivan@example.com");
        Long petrId = createSeller("Пётр", "petr@example.com");

        createTransaction(ivanId, "1000.00", "CASH");
        createTransaction(ivanId, "2000.00", "CARD");
        createTransaction(petrId, "1500.00", "TRANSFER");

        mockMvc.perform(get("/api/analytics/most-productive-seller")
                        .param("from", "2026-01-01T00:00:00")
                        .param("to", "2027-01-01T00:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ivanId))
                .andExpect(jsonPath("$.name").value("Иван"));
    }

    @Test
    void mostProductiveNoDataTest() throws Exception {
        mockMvc.perform(get("/api/analytics/most-productive-seller")
                        .param("from", "2030-01-01T00:00:00")
                        .param("to", "2030-12-31T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    void mostProductiveInvalidDateTest() throws Exception {
        mockMvc.perform(get("/api/analytics/most-productive-seller")
                        .param("from", "2027-01-01T00:00:00")
                        .param("to", "2026-01-01T00:00:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Начало периода должно быть раньше конца"));
    }

    @Test
    void sellersBelowThresholdTest() throws Exception {
        Long ivanId = createSeller("Иван", "ivan@example.com");
        Long petrId = createSeller("Пётр", "petr@example.com");

        createTransaction(ivanId, "500.00", "CASH");
        createTransaction(petrId, "3000.00", "CARD");

        mockMvc.perform(get("/api/analytics/sellers-below-threshold")
                        .param("from", "2026-01-01T00:00:00")
                        .param("to", "2027-01-01T00:00:00")
                        .param("threshold", "1000.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(ivanId))
                .andExpect(jsonPath("$[0].name").value("Иван"));
    }

    @Test
    void sellersBelowThresholdNoMatchesTest() throws Exception {
        Long sellerId = createSeller("Иван", "ivan@example.com");
        createTransaction(sellerId, "5000.00", "CASH");

        mockMvc.perform(get("/api/analytics/sellers-below-threshold")
                        .param("from", "2026-01-01T00:00:00")
                        .param("to", "2027-01-01T00:00:00")
                        .param("threshold", "100.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void sellersBelowThresholdInvalidDateTest() throws Exception {
        mockMvc.perform(get("/api/analytics/sellers-below-threshold")
                        .param("from", "2027-01-01T00:00:00")
                        .param("to", "2026-01-01T00:00:00")
                        .param("threshold", "1000.00"))
                .andExpect(status().isBadRequest());
    }


    private Long createSeller(String name, String contactInfo) throws Exception {
        SellerCreateDto dto = new SellerCreateDto(name, contactInfo);
        String response = mockMvc.perform(post("/api/sellers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    private void createTransaction(Long sellerId, String amount, String paymentType) throws Exception {
        String json = """
                {"sellerId": %d, "amount": %s, "paymentType": "%s"}
                """.formatted(sellerId, amount, paymentType);
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }
}