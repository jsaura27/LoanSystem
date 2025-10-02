package service;

import org.example.models.InterestData;
import org.example.models.Loan;
import org.example.repository.MemorySystem;
import org.example.services.LoanCalculatorService;
import org.example.services.LoanService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LoanServiceTest {

    private LoanService loanService;
    private MemorySystem repository;
    private LoanCalculatorService calculator;

    @BeforeEach
    void setUp() {
        repository = new MemorySystem();
        calculator = new LoanCalculatorService();
        loanService = new LoanService(repository, calculator);
    }

    @Test
    void createLoanAndCalculate_validInputs_createsLoanAndCalculation() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 3);
        BigDecimal amount = new BigDecimal("1000");
        String currency = "USD";
        BigDecimal baseRate = new BigDecimal("5");
        BigDecimal margin = new BigDecimal("1");

        InterestData result = loanService.createLoanAndCalculate(start, end, amount, currency, baseRate, margin);

        assertNotNull(result);
        assertNotNull(result.loanId());
        assertEquals(3, result.dailyAccruals().size());

        // Verify loan was saved
        Optional<Loan> savedLoan = repository.find(result.loanId());
        assertTrue(savedLoan.isPresent());
        assertEquals(start, savedLoan.get().startDate());
        assertEquals(end, savedLoan.get().endDate());

        // Verify result was saved
        Optional<InterestData> savedResult = repository.findResult(result.loanId());
        assertTrue(savedResult.isPresent());
        assertEquals(result.loanId(), savedResult.get().loanId());
    }

    @Test
    void updateLoanAndRecalculate_existingLoan_updatesAndRecalculates() {
        // Create initial loan
        InterestData initial = loanService.createLoanAndCalculate(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1"));

        // Update with new amount
        Optional<InterestData> updated = loanService.updateLoanAndRecalculate(
                initial.loanId(), null, null, new BigDecimal("2000"), null, null);

        assertTrue(updated.isPresent());
        assertEquals(initial.loanId(), updated.get().loanId());

        // Verify loan was updated
        Optional<Loan> updatedLoan = repository.find(initial.loanId());
        assertTrue(updatedLoan.isPresent());
        assertEquals(new BigDecimal("2000"), updatedLoan.get().amount());

        // Interest should be different due to new amount
        assertNotEquals(initial.totalInterestAccrued(), updated.get().totalInterestAccrued());
    }

    @Test
    void updateLoanAndRecalculate_nonExistentLoan_returnsEmpty() {
        Optional<InterestData> result = loanService.updateLoanAndRecalculate(
                UUID.randomUUID(), LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                new BigDecimal("1000"), new BigDecimal("5"), new BigDecimal("1"));

        assertTrue(result.isEmpty());
    }

    @Test
    void getAllLoans_emptyRepository_returnsEmptyList() {
        List<Loan> loans = loanService.getAllLoans();
        assertTrue(loans.isEmpty());
    }

    @Test
    void getAllLoans_withLoans_returnsAllLoans() {
        loanService.createLoanAndCalculate(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1"));
        loanService.createLoanAndCalculate(LocalDate.of(2024, 2, 1), LocalDate.of(2024, 2, 2),
                new BigDecimal("2000"), "EUR", new BigDecimal("4"), new BigDecimal("2"));

        List<Loan> loans = loanService.getAllLoans();
        assertEquals(2, loans.size());
    }

    @Test
    void getCalculationResult_existingResult_returnsResult() {
        InterestData created = loanService.createLoanAndCalculate(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1"));

        Optional<InterestData> result = loanService.getCalculationResult(created.loanId());
        assertTrue(result.isPresent());
        assertEquals(created.loanId(), result.get().loanId());
    }

    @Test
    void getCalculationResult_nonExistentResult_returnsEmpty() {
        Optional<InterestData> result = loanService.getCalculationResult(UUID.randomUUID());
        assertTrue(result.isEmpty());
    }

    @Test
    void getLoan_existingLoan_returnsLoan() {
        InterestData created = loanService.createLoanAndCalculate(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1"));

        Optional<Loan> loan = loanService.getLoan(created.loanId());
        assertTrue(loan.isPresent());
        assertEquals(created.loanId(), loan.get().id());
    }

    @Test
    void getLoan_nonExistentLoan_returnsEmpty() {
        Optional<Loan> loan = loanService.getLoan(UUID.randomUUID());
        assertTrue(loan.isEmpty());
    }
}
