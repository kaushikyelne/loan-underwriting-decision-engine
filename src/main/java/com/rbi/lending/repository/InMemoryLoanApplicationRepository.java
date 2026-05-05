package com.rbi.lending.repository;

import com.rbi.lending.domain.LoanApplicationRecord;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class InMemoryLoanApplicationRepository implements LoanApplicationRepository {

    private final ConcurrentMap<UUID, LoanApplicationRecord> dataStore = new ConcurrentHashMap<>();

    @Override
    public LoanApplicationRecord save(LoanApplicationRecord record) {
        dataStore.put(record.applicationId(), record);
        return record;
    }

    @Override
    public Optional<LoanApplicationRecord> findById(UUID applicationId) {
        return Optional.ofNullable(dataStore.get(applicationId));
    }

    @Override
    public List<LoanApplicationRecord> findAll() {
        return new ArrayList<>(dataStore.values());
    }
}
