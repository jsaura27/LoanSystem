package service;

import org.example.models.DailyAccrual;
import org.example.models.InterestData;
import org.example.models.Loan;
import org.example.services.LoanCalculatorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanCalculatorServiceTest {

    private LoanCalculatorService service;

    @BeforeEach
    void setUp() {
        service = new LoanCalculatorService();
    }

    @Test
    void calculateInterest_nullLoan_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateInterest(null));
    }

    @Test
    void calculateInterest_singleDayLoan_calculatesCorrectly() {
        // Loan for 1 day: $1000 at 5% base + 1% margin = 6% annual
        // Daily rate = 6% / 365 = 0.0164384%
        // Expected daily interest = $1000 * 0.000164384 = $0.164384 ≈ $0.16
        LocalDate date = LocalDate.of(2024, 1, 1);
        Loan loan = new Loan(null, date, date, new BigDecimal("1000"), "USD",
                new BigDecimal("5"), new BigDecimal("1"));

        InterestData result = service.calculateInterest(loan);

        assertEquals(1, result.dailyAccruals().size());
        DailyAccrual accrual = result.dailyAccruals().get(0);
        assertEquals(date, accrual.accrualDate());
        assertEquals(0, accrual.daysElapsed());

        // Base interest: 1000 * (5/100) / 365 = 0.1369863... ≈ 0.14
        assertEquals(new BigDecimal("0.14"), accrual.dailyInterestBase());

        // Total interest: 1000 * (6/100) / 365 = 0.1643835... ≈ 0.16
        assertEquals(new BigDecimal("0.16"), accrual.dailyInterestAccrued());

        assertEquals(new BigDecimal("0.14"), result.totalInterestBase());
        assertEquals(new BigDecimal("0.16"), result.totalInterestAccrued());
    }

    @Test
    void calculateInterest_threeDayLoan_calculatesCorrectly() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 3);
        Loan loan = new Loan(null, start, end, new BigDecimal("1000"), "USD",
                new BigDecimal("5"), new BigDecimal("1"));

        InterestData result = service.calculateInterest(loan);

        assertEquals(3, result.dailyAccruals().size());

        // Check first day
        DailyAccrual day1 = result.dailyAccruals().get(0);
        assertEquals(start, day1.accrualDate());
        assertEquals(0, day1.daysElapsed());

        // Check second day
        DailyAccrual day2 = result.dailyAccruals().get(1);
        assertEquals(start.plusDays(1), day2.accrualDate());
        assertEquals(1, day2.daysElapsed());

        // Check third day
        DailyAccrual day3 = result.dailyAccruals().get(2);
        assertEquals(end, day3.accrualDate());
        assertEquals(2, day3.daysElapsed());

        // Total should be 3x daily amount
        assertEquals(new BigDecimal("0.42"), result.totalInterestBase()); // 3 * 0.14
        assertEquals(new BigDecimal("0.48"), result.totalInterestAccrued()); // 3 * 0.16
    }

    @Test
    void calculateInterest_zeroInterestRates_calculatesZero() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 2);
        // Use very small positive values instead of zero since the Loan constructor requires positive rates
        Loan loan = new Loan(null, start, end, new BigDecimal("1000"), "USD",
                new BigDecimal("0.01"), new BigDecimal("0.01"));

        InterestData result = service.calculateInterest(loan);

        assertEquals(2, result.dailyAccruals().size());
        // With very small rates, the daily interest should be very close to zero
        for (DailyAccrual accrual : result.dailyAccruals()) {
            assertTrue(accrual.dailyInterestBase().compareTo(new BigDecimal("0.01")) < 0);
            assertTrue(accrual.dailyInterestAccrued().compareTo(new BigDecimal("0.01")) < 0);
        }
        assertTrue(result.totalInterestBase().compareTo(new BigDecimal("0.01")) < 0);
        assertTrue(result.totalInterestAccrued().compareTo(new BigDecimal("0.01")) < 0);
    }

    @Test
    void calculateInterest_highPrecisionCalculation_roundsCorrectly() {
        // Use amount and rates that create fractional pennies
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 1);
        Loan loan = new Loan(null, start, end, new BigDecimal("1234.56"), "USD",
                new BigDecimal("3.333"), new BigDecimal("1.111"));

        InterestData result = service.calculateInterest(loan);

        // Should round to 2 decimal places
        DailyAccrual accrual = result.dailyAccruals().get(0);
        assertTrue(accrual.dailyInterestBase().scale() <= 2);
        assertTrue(accrual.dailyInterestAccrued().scale() <= 2);
        assertTrue(result.totalInterestBase().scale() <= 2);
        assertTrue(result.totalInterestAccrued().scale() <= 2);
    }

    @Test
    void calculateInterest_yearBoundaryLoan_handlesCorrectly() {
        // Test over year boundary to ensure date calculations work
        LocalDate start = LocalDate.of(2023, 12, 30);
        LocalDate end = LocalDate.of(2024, 1, 2);
        Loan loan = new Loan(null, start, end, new BigDecimal("1000"), "USD",
                new BigDecimal("5"), new BigDecimal("1"));

        InterestData result = service.calculateInterest(loan);

        assertEquals(4, result.dailyAccruals().size());
        assertEquals(start, result.dailyAccruals().get(0).accrualDate());
        assertEquals(end, result.dailyAccruals().get(3).accrualDate());
    }

    @Test
    void calculateInterest_largeAmount_handlesCorrectly() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 1);
        Loan loan = new Loan(null, start, end, new BigDecimal("1000000"), "USD",
                new BigDecimal("5"), new BigDecimal("1"));

        InterestData result = service.calculateInterest(loan);

        // Should handle large amounts without overflow
        assertNotNull(result);
        assertTrue(result.totalInterestAccrued().compareTo(BigDecimal.ZERO) > 0);
    }
}
