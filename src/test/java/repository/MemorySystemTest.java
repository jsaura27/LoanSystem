package repository;

import org.example.models.InterestData;
import org.example.models.Loan;
import org.example.repository.MemorySystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemorySystemTest {

    private MemorySystem repository;
    private Loan testLoan;

    @BeforeEach
    void setUp() {
        repository = new MemorySystem();
        testLoan = new Loan(null, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 10),
                new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1"));
    }

    @Test
    void save_newLoan_storesAndReturnsLoan() {
        repository.saveLoan(testLoan);
        Optional<Loan> found = repository.find(testLoan.id());
        assertTrue(found.isPresent());
        assertEquals(testLoan.id(), found.get().id());
    }

    @Test
    void save_existingLoan_updatesLoan() {
        repository.saveLoan(testLoan);

        Loan updated = testLoan.withUpdatedTerms(null, null, new BigDecimal("2000"), null, null);
        repository.saveLoan(updated);

        Optional<Loan> found = repository.find(testLoan.id());
        assertTrue(found.isPresent());
        assertEquals(new BigDecimal("2000"), found.get().amount());
    }

    @Test
    void find_nonExistentLoan_returnsEmpty() {
        Optional<Loan> result = repository.find(UUID.randomUUID());
        assertTrue(result.isEmpty());
    }

    @Test
    void findAll_emptyRepository_returnsEmptyList() {
        List<Loan> loans = repository.findAll();
        assertTrue(loans.isEmpty());
    }

    @Test
    void findAll_withLoans_returnsAllLoans() {
        repository.saveLoan(testLoan);
        Loan loan2 = new Loan(null, LocalDate.of(2024, 2, 1), LocalDate.of(2024, 2, 10),
                new BigDecimal("2000"), "EUR", new BigDecimal("4"), new BigDecimal("2"));
        repository.saveLoan(loan2);

        List<Loan> loans = repository.findAll();
        assertEquals(2, loans.size());
    }

    @Test
    void saveResult_andFindResult_worksCorrectly() {
        InterestData result = new InterestData(testLoan.id(), List.of(), BigDecimal.ZERO, BigDecimal.ZERO);

        repository.saveInterestData(result);

        Optional<InterestData> found = repository.findResult(testLoan.id());
        assertTrue(found.isPresent());
        assertEquals(testLoan.id(), found.get().loanId());
    }

    @Test
    void findResult_nonExistent_returnsEmpty() {
        Optional<InterestData> result = repository.findResult(UUID.randomUUID());
        assertTrue(result.isEmpty());
    }

    @Test
    void saveResult_overwritesPrevious() {
        InterestData result1 = new InterestData(testLoan.id(), List.of(), new BigDecimal("100"), new BigDecimal("120"));
        InterestData result2 = new InterestData(testLoan.id(), List.of(), new BigDecimal("200"), new BigDecimal("240"));

        repository.saveInterestData(result1);
        repository.saveInterestData(result2);

        Optional<InterestData> found = repository.findResult(testLoan.id());
        assertTrue(found.isPresent());
        assertEquals(new BigDecimal("200"), found.get().totalInterestBase());
        assertEquals(new BigDecimal("240"), found.get().totalInterestAccrued());
    }
}
