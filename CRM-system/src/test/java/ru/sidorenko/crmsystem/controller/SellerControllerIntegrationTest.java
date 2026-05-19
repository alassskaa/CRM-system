package ru.sidorenko.crmsystem.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.sidorenko.crmsystem.dto.seller.SellerCreateDto;
import ru.sidorenko.crmsystem.dto.seller.SellerUpdateDto;
import ru.sidorenko.crmsystem.repository.SellerRepository;
import ru.sidorenko.crmsystem.repository.TransactionRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SellerControllerIntegrationTest extends AbstractIntegrationTest {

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
    void getAllSellers() throws Exception {
        mockMvc.perform(get("/api/sellers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void createSellerTest() throws Exception {
        SellerCreateDto dto = new SellerCreateDto("Иван", "ivan@example.com");

        mockMvc.perform(post("/api/sellers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.contactInfo").value("ivan@example.com"))
                .andExpect(jsonPath("$.registrationDate").exists());
    }

    @Test
    void createSellerEmptyNameTest() throws Exception {
        String invalidJson = """
                {"name": "", "contactInfo": "ivan@example.com"}
                """;

        mockMvc.perform(post("/api/sellers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void getSellerById() throws Exception {
        Long id = createSeller("Иван", "ivan@example.com");

        mockMvc.perform(get("/api/sellers/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Иван"));
    }

    @Test
    void getSellerByIdNotFoundExceptionTest() throws Exception {
        mockMvc.perform(get("/api/sellers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Продавец с id 999 не найден"));
    }

    @Test
    void updateSellerTest() throws Exception {
        Long id = createSeller("Иван", "ivan@example.com");
        SellerUpdateDto updateDto = new SellerUpdateDto("Пётр", null);

        mockMvc.perform(put("/api/sellers/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Пётр"))
                .andExpect(jsonPath("$.contactInfo").value("ivan@example.com"));
    }

    @Test
    void deleteSellerTest() throws Exception {
        Long id = createSeller("Иван", "ivan@example.com");

        mockMvc.perform(delete("/api/sellers/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/sellers/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void getSellerTransactionsSellerNotFoundException() throws Exception {
        mockMvc.perform(get("/api/sellers/999/transactions"))
                .andExpect(status().isNotFound());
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
}