package com.telegram.invoice.repository;

import com.telegram.invoice.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByTelegramUserId(Long telegramUserId);
    boolean existsByTelegramUserId(Long telegramUserId);
}
