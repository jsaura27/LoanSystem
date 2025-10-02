package org.example.repository;

import org.example.models.InterestData;
import org.example.models.Loan;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MemorySystem {

    private final Map<UUID, Loan> loans = new ConcurrentHashMap<>();
    private final Map<UUID, InterestData> interestsData = new ConcurrentHashMap<>();

    public void saveLoan(Loan loan) {
        loans.put(loan.id(), loan);
    }

    public void saveInterestData(InterestData data) {
        interestsData.put(data.loanId(), data);
    }

    public Optional<Loan> find(UUID id) {
        return Optional.ofNullable(loans.get(id));
    }

    public Optional<InterestData> findResult(UUID id) {
        return Optional.ofNullable(interestsData.get(id));
    }

    public List<Loan> findAll() {
        return new ArrayList<>(loans.values());
    }
}
