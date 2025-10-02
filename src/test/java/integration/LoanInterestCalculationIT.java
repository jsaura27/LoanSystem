package integration;

import org.example.models.DailyAccrual;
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

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test covering complete loan interest calculation workflow.
 */
class LoanInterestCalculationIT {

    private LoanService loanService;

    @BeforeEach
    void setUp() {
        MemorySystem repository = new MemorySystem();
        LoanCalculatorService calculator = new LoanCalculatorService();
        loanService = new LoanService(repository, calculator);
    }

    @Test
    void completeWorkflow_createUpdateViewLoan_worksEndToEnd() {
        // 1. Create a loan calculation
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 7); // 7 days
        BigDecimal amount = new BigDecimal("10000");
        String currency = "USD";
        BigDecimal baseRate = new BigDecimal("5.0"); // 5%
        BigDecimal margin = new BigDecimal("1.5"); // 1.5%

        InterestData initialResult = loanService.createLoanAndCalculate(start, end, amount, currency, baseRate, margin);

        // Verify initial calculation
        assertNotNull(initialResult);
        assertEquals(7, initialResult.dailyAccruals().size());
        assertTrue(initialResult.totalInterestBase().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(initialResult.totalInterestAccrued().compareTo(initialResult.totalInterestBase()) > 0);

        // Verify daily accrual structure
        List<DailyAccrual> accruals = initialResult.dailyAccruals();
        for (int i = 0; i < accruals.size(); i++) {
            DailyAccrual accrual = accruals.get(i);
            assertEquals(start.plusDays(i), accrual.accrualDate());
            assertEquals(i, accrual.daysElapsed());
            assertTrue(accrual.dailyInterestBase().compareTo(BigDecimal.ZERO) > 0);
            assertTrue(accrual.dailyInterestAccrued().compareTo(accrual.dailyInterestBase()) > 0);
        }

        // 2. Verify loan appears in historic loans
        List<Loan> allLoans = loanService.getAllLoans();
        assertEquals(1, allLoans.size());
        Loan savedLoan = allLoans.get(0);
        assertEquals(initialResult.loanId(), savedLoan.id());
        assertEquals(amount, savedLoan.amount());
        assertEquals(currency, savedLoan.currency());

        // 3. Update the loan with different parameters
        LocalDate newEnd = LocalDate.of(2024, 1, 10); // 10 days now
        BigDecimal newAmount = new BigDecimal("15000");
        BigDecimal newMargin = new BigDecimal("2.0");

        Optional<InterestData> updatedResult = loanService.updateLoanAndRecalculate(
                initialResult.loanId(), null, newEnd, newAmount, null, newMargin);

        assertTrue(updatedResult.isPresent());
        InterestData updated = updatedResult.get();

        // Verify update took effect
        assertEquals(10, updated.dailyAccruals().size()); // 10 days now
        assertEquals(initialResult.loanId(), updated.loanId()); // Same loan ID
        assertTrue(updated.totalInterestAccrued().compareTo(initialResult.totalInterestAccrued()) > 0); // Higher interest

        // 4. Verify updated loan in repository
        Optional<Loan> updatedLoan = loanService.getLoan(initialResult.loanId());
        assertTrue(updatedLoan.isPresent());
        assertEquals(newAmount, updatedLoan.get().amount());
        assertEquals(newEnd, updatedLoan.get().endDate());
        assertEquals(newMargin, updatedLoan.get().marginPercent());

        // 5. Verify calculation result can be retrieved separately
        Optional<InterestData> retrievedResult = loanService.getCalculationResult(initialResult.loanId());
        assertTrue(retrievedResult.isPresent());
        assertEquals(updated.totalInterestAccrued(), retrievedResult.get().totalInterestAccrued());
    }

    @Test
    void multipleLoans_independentCalculations_workCorrectly() {
        // Create multiple loans with different parameters
        InterestData loan1 = loanService.createLoanAndCalculate(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 5),
                new BigDecimal("5000"), "USD", new BigDecimal("3.0"), new BigDecimal("1.0"));

        InterestData loan2 = loanService.createLoanAndCalculate(
                LocalDate.of(2024, 2, 1), LocalDate.of(2024, 2, 3),
                new BigDecimal("10000"), "EUR", new BigDecimal("4.5"), new BigDecimal("0.5"));

        // Verify both loans exist independently
        List<Loan> allLoans = loanService.getAllLoans();
        assertEquals(2, allLoans.size());

        // Verify calculations are independent
        assertNotEquals(loan1.loanId(), loan2.loanId());
        assertNotEquals(loan1.totalInterestAccrued(), loan2.totalInterestAccrued());

        // Update one loan shouldn't affect the other
        Optional<InterestData> updatedLoan1 = loanService.updateLoanAndRecalculate(
                loan1.loanId(), null, null, new BigDecimal("7500"), null, null);

        assertTrue(updatedLoan1.isPresent());

        // Loan2 should remain unchanged
        Optional<InterestData> loan2Result = loanService.getCalculationResult(loan2.loanId());
        assertTrue(loan2Result.isPresent());
        assertEquals(loan2.totalInterestAccrued(), loan2Result.get().totalInterestAccrued());
    }

    @Test
    void edgeCases_sameDayLoanAndZeroRates_handleCorrectly() {
        // Same day loan
        InterestData sameDayLoan = loanService.createLoanAndCalculate(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 1),
                new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1"));

        assertEquals(1, sameDayLoan.dailyAccruals().size());
        assertEquals(0, sameDayLoan.dailyAccruals().get(0).daysElapsed());

        // Zero rates loan
        InterestData zeroRatesLoan = loanService.createLoanAndCalculate(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 3),
                new BigDecimal("1000"), "USD", new BigDecimal("0.01"), new BigDecimal("0.01"));

        // With very small rates, totals should be very close to zero
        assertTrue(zeroRatesLoan.totalInterestBase().compareTo(new BigDecimal("0.10")) < 0);
        assertTrue(zeroRatesLoan.totalInterestAccrued().compareTo(new BigDecimal("0.10")) < 0);
    }
}
