package com.rbi.lending.repository;

import com.rbi.lending.domain.LoanApplicationRecord;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoanApplicationRepository {
    LoanApplicationRecord save(LoanApplicationRecord record);

    Optional<LoanApplicationRecord> findById(UUID applicationId);

    List<LoanApplicationRecord> findAll();
}
