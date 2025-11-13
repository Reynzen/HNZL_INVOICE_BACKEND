package com.telegram.invoice.service;

import com.telegram.invoice.dto.CompanyDTO;
import com.telegram.invoice.mapper.CompanyMapper;
import com.telegram.invoice.model.Company;
import com.telegram.invoice.repository.CompanyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private CompanyMapper companyMapper;

    @InjectMocks
    private CompanyService companyService;

    private Company testCompany;
    private CompanyDTO testCompanyDTO;
    private Long telegramUserId;

    @BeforeEach
    void setUp() {
        telegramUserId = 123456789L;

        testCompany = new Company();
        testCompany.setId(1L);
        testCompany.setTelegramUserId(telegramUserId);
        testCompany.setCompanyName("Test Company");
        testCompany.setAddress("123 Test St");
        testCompany.setEmail("test@company.com");
        testCompany.setInvoicePrefix("TST");

        testCompanyDTO = new CompanyDTO();
        testCompanyDTO.setId(1L);
        testCompanyDTO.setCompanyName("Test Company");
        testCompanyDTO.setAddress("123 Test St");
        testCompanyDTO.setEmail("test@company.com");
        testCompanyDTO.setInvoicePrefix("TST");
    }

    @Test
    void getCompanyByTelegramUserId_WhenCompanyExists_ShouldReturnCompanyDTO() {
        // Arrange
        when(companyRepository.findByTelegramUserId(telegramUserId))
                .thenReturn(Optional.of(testCompany));
        when(companyMapper.toDTO(testCompany)).thenReturn(testCompanyDTO);

        // Act
        CompanyDTO result = companyService.getCompanyByTelegramUserId(telegramUserId);

        // Assert
        assertNotNull(result);
        assertEquals(testCompanyDTO.getCompanyName(), result.getCompanyName());
        assertEquals(testCompanyDTO.getEmail(), result.getEmail());
        verify(companyRepository, times(1)).findByTelegramUserId(telegramUserId);
        verify(companyMapper, times(1)).toDTO(testCompany);
    }

    @Test
    void getCompanyByTelegramUserId_WhenCompanyDoesNotExist_ShouldReturnNull() {
        // Arrange
        when(companyRepository.findByTelegramUserId(telegramUserId))
                .thenReturn(Optional.empty());

        // Act
        CompanyDTO result = companyService.getCompanyByTelegramUserId(telegramUserId);

        // Assert
        assertNull(result);
        verify(companyRepository, times(1)).findByTelegramUserId(telegramUserId);
        verify(companyMapper, never()).toDTO(any());
    }

    @Test
    void createOrUpdateCompany_WhenCompanyDoesNotExist_ShouldCreateNewCompany() {
        // Arrange
        when(companyRepository.findByTelegramUserId(telegramUserId))
                .thenReturn(Optional.empty());
        when(companyRepository.save(any(Company.class))).thenReturn(testCompany);
        when(companyMapper.toDTO(testCompany)).thenReturn(testCompanyDTO);
        doNothing().when(companyMapper).updateEntityFromDTO(eq(testCompanyDTO), any(Company.class));

        // Act
        CompanyDTO result = companyService.createOrUpdateCompany(telegramUserId, testCompanyDTO);

        // Assert
        assertNotNull(result);
        assertEquals(testCompanyDTO.getCompanyName(), result.getCompanyName());
        verify(companyRepository, times(1)).findByTelegramUserId(telegramUserId);
        verify(companyRepository, times(1)).save(any(Company.class));
        verify(companyMapper, times(1)).updateEntityFromDTO(eq(testCompanyDTO), any(Company.class));
    }

    @Test
    void createOrUpdateCompany_WhenCompanyExists_ShouldUpdateExistingCompany() {
        // Arrange
        when(companyRepository.findByTelegramUserId(telegramUserId))
                .thenReturn(Optional.of(testCompany));
        when(companyRepository.save(testCompany)).thenReturn(testCompany);
        when(companyMapper.toDTO(testCompany)).thenReturn(testCompanyDTO);
        doNothing().when(companyMapper).updateEntityFromDTO(testCompanyDTO, testCompany);

        // Act
        CompanyDTO result = companyService.createOrUpdateCompany(telegramUserId, testCompanyDTO);

        // Assert
        assertNotNull(result);
        assertEquals(testCompanyDTO.getCompanyName(), result.getCompanyName());
        verify(companyRepository, times(1)).findByTelegramUserId(telegramUserId);
        verify(companyRepository, times(1)).save(testCompany);
        verify(companyMapper, times(1)).updateEntityFromDTO(testCompanyDTO, testCompany);
    }

    @Test
    void companyExists_WhenCompanyExists_ShouldReturnTrue() {
        // Arrange
        when(companyRepository.existsByTelegramUserId(telegramUserId)).thenReturn(true);

        // Act
        boolean result = companyService.companyExists(telegramUserId);

        // Assert
        assertTrue(result);
        verify(companyRepository, times(1)).existsByTelegramUserId(telegramUserId);
    }

    @Test
    void companyExists_WhenCompanyDoesNotExist_ShouldReturnFalse() {
        // Arrange
        when(companyRepository.existsByTelegramUserId(telegramUserId)).thenReturn(false);

        // Act
        boolean result = companyService.companyExists(telegramUserId);

        // Assert
        assertFalse(result);
        verify(companyRepository, times(1)).existsByTelegramUserId(telegramUserId);
    }
}
