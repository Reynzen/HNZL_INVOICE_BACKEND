package com.telegram.invoice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telegram.invoice.dto.CompanyDTO;
import com.telegram.invoice.model.Company;
import com.telegram.invoice.repository.CompanyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CompanyIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CompanyRepository companyRepository;

    private Long telegramUserId;
    private CompanyDTO companyDTO;

    @BeforeEach
    void setUp() {
        companyRepository.deleteAll();

        telegramUserId = 987654321L;

        companyDTO = new CompanyDTO();
        companyDTO.setCompanyName("Integration Test Company");
        companyDTO.setAddress("456 Integration Ave");
        companyDTO.setCity("Test City");
        companyDTO.setState("TC");
        companyDTO.setZipCode("12345");
        companyDTO.setCountry("Test Country");
        companyDTO.setEmail("integration@test.com");
        companyDTO.setPhone("+9876543210");
        companyDTO.setTaxId("TAX-123");
        companyDTO.setInvoicePrefix("INT");
    }

    @Test
    void fullCompanyLifecycle_CreateUpdateAndRetrieve_ShouldWorkCorrectly() throws Exception {
        // 1. Check company doesn't exist initially
        mockMvc.perform(get("/api/company/exists")
                        .header("X-Telegram-User-Id", telegramUserId))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));

        // 2. Get company when it doesn't exist
        mockMvc.perform(get("/api/company")
                        .header("X-Telegram-User-Id", telegramUserId))
                .andExpect(status().isNotFound());

        // 3. Create company
        mockMvc.perform(post("/api/company")
                        .header("X-Telegram-User-Id", telegramUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(companyDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.companyName").value("Integration Test Company"))
                .andExpect(jsonPath("$.email").value("integration@test.com"))
                .andExpect(jsonPath("$.invoicePrefix").value("INT"));

        // 4. Verify company exists
        mockMvc.perform(get("/api/company/exists")
                        .header("X-Telegram-User-Id", telegramUserId))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // 5. Get company details
        mockMvc.perform(get("/api/company")
                        .header("X-Telegram-User-Id", telegramUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Integration Test Company"))
                .andExpect(jsonPath("$.email").value("integration@test.com"));

        // 6. Update company
        companyDTO.setCompanyName("Updated Company Name");
        companyDTO.setEmail("updated@test.com");

        mockMvc.perform(post("/api/company")
                        .header("X-Telegram-User-Id", telegramUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(companyDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Updated Company Name"))
                .andExpect(jsonPath("$.email").value("updated@test.com"));

        // 7. Verify only one company exists for this user
        assertEquals(1, companyRepository.findAll().size());

        Company savedCompany = companyRepository.findByTelegramUserId(telegramUserId).orElse(null);
        assertNotNull(savedCompany);
        assertEquals("Updated Company Name", savedCompany.getCompanyName());
        assertEquals("updated@test.com", savedCompany.getEmail());
    }

    @Test
    void createCompany_WithInvalidData_ShouldReturnValidationErrors() throws Exception {
        // Missing required fields
        CompanyDTO invalidDTO = new CompanyDTO();
        invalidDTO.setPhone("+123456");

        mockMvc.perform(post("/api/company")
                        .header("X-Telegram-User-Id", telegramUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void createCompany_WithInvalidEmail_ShouldReturnValidationError() throws Exception {
        companyDTO.setEmail("not-an-email");

        mockMvc.perform(post("/api/company")
                        .header("X-Telegram-User-Id", telegramUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(companyDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void multipleUsers_ShouldHaveSeparateCompanies() throws Exception {
        Long user1 = 111L;
        Long user2 = 222L;

        // Create company for user 1
        CompanyDTO company1 = new CompanyDTO();
        company1.setCompanyName("Company 1");
        company1.setAddress("Address 1");
        company1.setEmail("user1@test.com");

        mockMvc.perform(post("/api/company")
                        .header("X-Telegram-User-Id", user1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(company1)))
                .andExpect(status().isOk());

        // Create company for user 2
        CompanyDTO company2 = new CompanyDTO();
        company2.setCompanyName("Company 2");
        company2.setAddress("Address 2");
        company2.setEmail("user2@test.com");

        mockMvc.perform(post("/api/company")
                        .header("X-Telegram-User-Id", user2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(company2)))
                .andExpect(status().isOk());

        // Verify user 1 gets their company
        mockMvc.perform(get("/api/company")
                        .header("X-Telegram-User-Id", user1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Company 1"));

        // Verify user 2 gets their company
        mockMvc.perform(get("/api/company")
                        .header("X-Telegram-User-Id", user2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Company 2"));

        // Verify we have 2 companies in database
        assertEquals(2, companyRepository.findAll().size());
    }
}
