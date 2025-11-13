package com.telegram.invoice.service;

import com.telegram.invoice.dto.InvoiceDTO;
import com.telegram.invoice.mapper.InvoiceItemMapper;
import com.telegram.invoice.mapper.InvoiceMapper;
import com.telegram.invoice.model.Company;
import com.telegram.invoice.model.Invoice;
import com.telegram.invoice.model.InvoiceItem;
import com.telegram.invoice.repository.CompanyRepository;
import com.telegram.invoice.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final CompanyRepository companyRepository;
    private final InvoiceMapper invoiceMapper;
    private final InvoiceItemMapper invoiceItemMapper;

    @Transactional(readOnly = true)
    public List<InvoiceDTO> getAllInvoicesByTelegramUserId(Long telegramUserId) {
        Company company = companyRepository.findByTelegramUserId(telegramUserId)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        return invoiceRepository.findByCompanyIdOrderByCreatedAtDesc(company.getId())
                .stream()
                .map(invoiceMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InvoiceDTO getInvoiceById(Long id, Long telegramUserId) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        validateInvoiceOwnership(invoice, telegramUserId);
        return invoiceMapper.toDTO(invoice);
    }

    @Transactional
    public InvoiceDTO createInvoice(Long telegramUserId, InvoiceDTO invoiceDTO) {
        Company company = companyRepository.findByTelegramUserId(telegramUserId)
                .orElseThrow(() -> new RuntimeException("Company not found. Please set up your company details first."));

        Invoice invoice = invoiceMapper.toEntity(invoiceDTO);
        invoice.setCompany(company);
        invoice.setInvoiceNumber(generateInvoiceNumber(company));

        // Map invoice items and set the invoice reference
        invoice.getItems().clear();
        final Invoice finalInvoice = invoice;
        invoiceDTO.getItems().forEach(itemDTO -> {
            InvoiceItem item = invoiceItemMapper.toEntity(itemDTO);
            item.setInvoice(finalInvoice);
            item.calculateTotal();
            finalInvoice.getItems().add(item);
        });

        invoice.calculateTotals();
        Invoice savedInvoice = invoiceRepository.save(invoice);

        return invoiceMapper.toDTO(savedInvoice);
    }

    @Transactional
    public InvoiceDTO updateInvoice(Long id, Long telegramUserId, InvoiceDTO invoiceDTO) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        validateInvoiceOwnership(invoice, telegramUserId);

        // Clear existing items and update from DTO
        invoice.getItems().clear();
        invoiceMapper.updateEntityFromDTO(invoiceDTO, invoice);

        // Map new items
        final Invoice finalInvoice = invoice;
        invoiceDTO.getItems().forEach(itemDTO -> {
            InvoiceItem item = invoiceItemMapper.toEntity(itemDTO);
            item.setInvoice(finalInvoice);
            item.calculateTotal();
            finalInvoice.getItems().add(item);
        });

        invoice.calculateTotals();
        Invoice savedInvoice = invoiceRepository.save(invoice);

        return invoiceMapper.toDTO(savedInvoice);
    }

    @Transactional
    public void deleteInvoice(Long id, Long telegramUserId) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        validateInvoiceOwnership(invoice, telegramUserId);
        invoiceRepository.delete(invoice);
    }

    private void validateInvoiceOwnership(Invoice invoice, Long telegramUserId) {
        if (!invoice.getCompany().getTelegramUserId().equals(telegramUserId)) {
            throw new RuntimeException("Unauthorized access to invoice");
        }
    }

    /**
     * Generates invoice number in format: PREFIXMM/YYYY
     * Example: INV10/2025
     *
     * @param company The company for which to generate the invoice number
     * @return Generated invoice number
     */
    private String generateInvoiceNumber(Company company) {
        String prefix = company.getInvoicePrefix();
        if (prefix == null || prefix.trim().isEmpty()) {
            prefix = "INV";
        }

        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yyyy");
        String datePart = now.format(formatter);

        return prefix + datePart;
    }
}
