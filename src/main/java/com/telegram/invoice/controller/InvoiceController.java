package com.telegram.invoice.controller;

import com.telegram.invoice.dto.InvoiceDTO;
import com.telegram.invoice.service.InvoiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    /**
     * Get all invoices for the current user
     * @param telegramUserId User ID from Telegram
     * @return List of invoices
     */
    @GetMapping
    public ResponseEntity<List<InvoiceDTO>> getAllInvoices(
            @RequestHeader("X-Telegram-User-Id") Long telegramUserId) {
        List<InvoiceDTO> invoices = invoiceService.getAllInvoicesByTelegramUserId(telegramUserId);
        return ResponseEntity.ok(invoices);
    }

    /**
     * Get a specific invoice by ID
     * @param id Invoice ID
     * @param telegramUserId User ID from Telegram
     * @return Invoice details
     */
    @GetMapping("/{id}")
    public ResponseEntity<InvoiceDTO> getInvoiceById(
            @PathVariable Long id,
            @RequestHeader("X-Telegram-User-Id") Long telegramUserId) {
        InvoiceDTO invoice = invoiceService.getInvoiceById(id, telegramUserId);
        return ResponseEntity.ok(invoice);
    }

    /**
     * Create a new invoice
     * @param telegramUserId User ID from Telegram
     * @param invoiceDTO Invoice data
     * @return Created invoice
     */
    @PostMapping
    public ResponseEntity<InvoiceDTO> createInvoice(
            @RequestHeader("X-Telegram-User-Id") Long telegramUserId,
            @Valid @RequestBody InvoiceDTO invoiceDTO) {
        InvoiceDTO createdInvoice = invoiceService.createInvoice(telegramUserId, invoiceDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdInvoice);
    }

    /**
     * Update an existing invoice
     * @param id Invoice ID
     * @param telegramUserId User ID from Telegram
     * @param invoiceDTO Updated invoice data
     * @return Updated invoice
     */
    @PutMapping("/{id}")
    public ResponseEntity<InvoiceDTO> updateInvoice(
            @PathVariable Long id,
            @RequestHeader("X-Telegram-User-Id") Long telegramUserId,
            @Valid @RequestBody InvoiceDTO invoiceDTO) {
        InvoiceDTO updatedInvoice = invoiceService.updateInvoice(id, telegramUserId, invoiceDTO);
        return ResponseEntity.ok(updatedInvoice);
    }

    /**
     * Delete an invoice
     * @param id Invoice ID
     * @param telegramUserId User ID from Telegram
     * @return No content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(
            @PathVariable Long id,
            @RequestHeader("X-Telegram-User-Id") Long telegramUserId) {
        invoiceService.deleteInvoice(id, telegramUserId);
        return ResponseEntity.noContent().build();
    }
}
