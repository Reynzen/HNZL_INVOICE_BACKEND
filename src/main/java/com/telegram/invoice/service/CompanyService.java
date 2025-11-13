package com.telegram.invoice.service;

import com.telegram.invoice.dto.CompanyDTO;
import com.telegram.invoice.mapper.CompanyMapper;
import com.telegram.invoice.model.Company;
import com.telegram.invoice.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyMapper companyMapper;

    @Transactional(readOnly = true)
    public CompanyDTO getCompanyByTelegramUserId(Long telegramUserId) {
        return companyRepository.findByTelegramUserId(telegramUserId)
                .map(companyMapper::toDTO)
                .orElse(null);
    }

    @Transactional
    public CompanyDTO createOrUpdateCompany(Long telegramUserId, CompanyDTO companyDTO) {
        Company company = companyRepository.findByTelegramUserId(telegramUserId)
                .orElse(new Company());

        company.setTelegramUserId(telegramUserId);
        companyMapper.updateEntityFromDTO(companyDTO, company);

        company = companyRepository.save(company);
        return companyMapper.toDTO(company);
    }

    @Transactional(readOnly = true)
    public boolean companyExists(Long telegramUserId) {
        return companyRepository.existsByTelegramUserId(telegramUserId);
    }
}
