package ru.sidorenko.crmsystem.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.sidorenko.crmsystem.dto.seller.SellerCreateDto;
import ru.sidorenko.crmsystem.dto.transaction.TransactionCreateDto;
import ru.sidorenko.crmsystem.entity.PaymentType;
import ru.sidorenko.crmsystem.repository.SellerRepository;
import ru.sidorenko.crmsystem.repository.TransactionRepository;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TransactionControllerIntegrationTest extends AbstractIntegrationTest {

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
    void createTransactionTest() throws Exception {
        Long sellerId = createSeller("Иван", "ivan@example.com");
        TransactionCreateDto dto = new TransactionCreateDto(
                sellerId, new BigDecimal("1500.00"), PaymentType.CARD);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.seller.id").value(sellerId))
                .andExpect(jsonPath("$.seller.name").value("Иван"))
                .andExpect(jsonPath("$.amount").value(1500.00))
                .andExpect(jsonPath("$.paymentType").value("CARD"))
                .andExpect(jsonPath("$.transactionDate").exists());
    }

    @Test
    void createTransactionSellerNotFoudExceptionTest() throws Exception {
        TransactionCreateDto dto = new TransactionCreateDto(
                999L, new BigDecimal("1500.00"), PaymentType.CARD);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Продавец с id 999 не найден"));
    }

    @Test
    void createTransactionSellerDeletedExceptionTest() throws Exception {
        Long sellerId = createSeller("Иван", "ivan@example.com");
        mockMvc.perform(delete("/api/sellers/" + sellerId))
                .andExpect(status().isNoContent());

        TransactionCreateDto dto = new TransactionCreateDto(
                sellerId, new BigDecimal("1500.00"), PaymentType.CARD);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createTransactionNegativeAmountTest() throws Exception {
        Long sellerId = createSeller("Иван", "ivan@example.com");
        String invalidJson = """
                {"sellerId": %d, "amount": -100, "paymentType": "CARD"}
                """.formatted(sellerId);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTransactionNoPaymentTypeExceptionTest() throws Exception {
        Long sellerId = createSeller("Иван", "ivan@example.com");
        String invalidJson = """
                {"sellerId": %d, "amount": 100.00}
                """.formatted(sellerId);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllTransactionsTest() throws Exception {
        Long sellerId = createSeller("Иван", "ivan@example.com");
        createTransaction(sellerId, "1000.00", "CASH");
        createTransaction(sellerId, "2000.00", "CARD");

        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getTransactionByIdNotFoundException() throws Exception {
        mockMvc.perform(get("/api/transactions/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Транзакция с id 999 не найдена"));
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