package com.telegram.invoice.controller;

import com.telegram.invoice.dto.CompanyDTO;
import com.telegram.invoice.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping
    public ResponseEntity<CompanyDTO> getCompany(@RequestHeader("X-Telegram-User-Id") Long telegramUserId) {
        CompanyDTO company = companyService.getCompanyByTelegramUserId(telegramUserId);
        if (company == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(company);
    }

    @PostMapping
    public ResponseEntity<CompanyDTO> createOrUpdateCompany(
            @RequestHeader("X-Telegram-User-Id") Long telegramUserId,
            @Valid @RequestBody CompanyDTO companyDTO) {
        CompanyDTO savedCompany = companyService.createOrUpdateCompany(telegramUserId, companyDTO);
        return ResponseEntity.ok(savedCompany);
    }

    @GetMapping("/exists")
    public ResponseEntity<Boolean> checkCompanyExists(@RequestHeader("X-Telegram-User-Id") Long telegramUserId) {
        boolean exists = companyService.companyExists(telegramUserId);
        return ResponseEntity.ok(exists);
    }
}
