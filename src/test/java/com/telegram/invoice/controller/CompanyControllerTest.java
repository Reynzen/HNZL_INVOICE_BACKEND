package com.telegram.invoice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telegram.invoice.dto.CompanyDTO;
import com.telegram.invoice.service.CompanyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CompanyController.class)
class CompanyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CompanyService companyService;

    private CompanyDTO testCompanyDTO;
    private Long telegramUserId;

    @BeforeEach
    void setUp() {
        telegramUserId = 123456789L;

        testCompanyDTO = new CompanyDTO();
        testCompanyDTO.setId(1L);
        testCompanyDTO.setCompanyName("Test Company");
        testCompanyDTO.setAddress("123 Test St");
        testCompanyDTO.setCity("Test City");
        testCompanyDTO.setEmail("test@company.com");
        testCompanyDTO.setPhone("+1234567890");
        testCompanyDTO.setInvoicePrefix("TST");
    }

    @Test
    void getCompany_WhenCompanyExists_ShouldReturnCompanyDTO() throws Exception {
        // Arrange
        when(companyService.getCompanyByTelegramUserId(telegramUserId))
                .thenReturn(testCompanyDTO);

        // Act & Assert
        mockMvc.perform(get("/api/company")
                        .header("X-Telegram-User-Id", telegramUserId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.companyName").value("Test Company"))
                .andExpect(jsonPath("$.email").value("test@company.com"))
                .andExpect(jsonPath("$.invoicePrefix").value("TST"));

        verify(companyService, times(1)).getCompanyByTelegramUserId(telegramUserId);
    }

    @Test
    void getCompany_WhenCompanyDoesNotExist_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(companyService.getCompanyByTelegramUserId(telegramUserId))
                .thenReturn(null);

        // Act & Assert
        mockMvc.perform(get("/api/company")
                        .header("X-Telegram-User-Id", telegramUserId))
                .andExpect(status().isNotFound());

        verify(companyService, times(1)).getCompanyByTelegramUserId(telegramUserId);
    }

    @Test
    void createOrUpdateCompany_WithValidData_ShouldReturnCompanyDTO() throws Exception {
        // Arrange
        when(companyService.createOrUpdateCompany(eq(telegramUserId), any(CompanyDTO.class)))
                .thenReturn(testCompanyDTO);

        // Act & Assert
        mockMvc.perform(post("/api/company")
                        .header("X-Telegram-User-Id", telegramUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testCompanyDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.companyName").value("Test Company"))
                .andExpect(jsonPath("$.email").value("test@company.com"));

        verify(companyService, times(1)).createOrUpdateCompany(eq(telegramUserId), any(CompanyDTO.class));
    }

    @Test
    void createOrUpdateCompany_WithInvalidEmail_ShouldReturnBadRequest() throws Exception {
        // Arrange
        testCompanyDTO.setEmail("invalid-email");

        // Act & Assert
        mockMvc.perform(post("/api/company")
                        .header("X-Telegram-User-Id", telegramUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testCompanyDTO)))
                .andExpect(status().isBadRequest());

        verify(companyService, never()).createOrUpdateCompany(any(), any());
    }

    @Test
    void createOrUpdateCompany_WithMissingCompanyName_ShouldReturnBadRequest() throws Exception {
        // Arrange
        testCompanyDTO.setCompanyName(null);

        // Act & Assert
        mockMvc.perform(post("/api/company")
                        .header("X-Telegram-User-Id", telegramUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testCompanyDTO)))
                .andExpect(status().isBadRequest());

        verify(companyService, never()).createOrUpdateCompany(any(), any());
    }

    @Test
    void createOrUpdateCompany_WithMissingAddress_ShouldReturnBadRequest() throws Exception {
        // Arrange
        testCompanyDTO.setAddress(null);

        // Act & Assert
        mockMvc.perform(post("/api/company")
                        .header("X-Telegram-User-Id", telegramUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testCompanyDTO)))
                .andExpect(status().isBadRequest());

        verify(companyService, never()).createOrUpdateCompany(any(), any());
    }

    @Test
    void checkCompanyExists_WhenCompanyExists_ShouldReturnTrue() throws Exception {
        // Arrange
        when(companyService.companyExists(telegramUserId)).thenReturn(true);

        // Act & Assert
        mockMvc.perform(get("/api/company/exists")
                        .header("X-Telegram-User-Id", telegramUserId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("true"));

        verify(companyService, times(1)).companyExists(telegramUserId);
    }

    @Test
    void checkCompanyExists_WhenCompanyDoesNotExist_ShouldReturnFalse() throws Exception {
        // Arrange
        when(companyService.companyExists(telegramUserId)).thenReturn(false);

        // Act & Assert
        mockMvc.perform(get("/api/company/exists")
                        .header("X-Telegram-User-Id", telegramUserId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("false"));

        verify(companyService, times(1)).companyExists(telegramUserId);
    }
}
