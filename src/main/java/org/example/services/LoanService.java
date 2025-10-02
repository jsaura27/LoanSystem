package org.example.services;

import org.example.models.InterestData;
import org.example.models.Loan;
import org.example.repository.MemorySystem;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class LoanService {

    private final MemorySystem repository;
    private final LoanCalculatorService calculator;

    public LoanService(MemorySystem repository, LoanCalculatorService calculator) {
        this.repository = repository;
        this.calculator = calculator;
    }

    public InterestData createLoanAndCalculate(LocalDate startDate, LocalDate endDate,
                                               BigDecimal amount, String currency,
                                               BigDecimal baseRate, BigDecimal margin) {
        Loan loan = new Loan(null, startDate, endDate, amount, currency, baseRate, margin);
        return saveAndCalculate(loan);

    }

    public Optional<InterestData> updateLoanAndRecalculate(UUID loanId, LocalDate newStart,
                                                           LocalDate newEnd, BigDecimal newAmount,
                                                           BigDecimal newBaseRate, BigDecimal newMargin) {
        Optional<Loan> existingLoan = repository.find(loanId);
        if (existingLoan.isEmpty()) {
            return Optional.empty();
        }

        Loan updatedLoan = existingLoan.get().withUpdatedTerms(newStart, newEnd, newAmount, newBaseRate, newMargin);

        return Optional.of(saveAndCalculate(updatedLoan));
    }

    private InterestData saveAndCalculate(Loan loan) {
        repository.saveLoan(loan);
        InterestData result = calculator.calculateInterest(loan);
        repository.saveInterestData(result);
        return result;
    }

    public List<Loan> getAllLoans() {
        return repository.findAll();
    }

    public Optional<InterestData> getCalculationResult(UUID loanId) {
        return repository.findResult(loanId);
    }

    public Optional<Loan> getLoan(UUID loanId) {
        return repository.find(loanId);
    }
}
