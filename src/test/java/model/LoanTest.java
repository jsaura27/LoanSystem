package model;

import org.example.models.Loan;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LoanTest {

    @Test
    void constructor_validInputs_createsLoan() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 31);
        BigDecimal amount = new BigDecimal("10000");
        String currency = "USD";
        BigDecimal baseRate = new BigDecimal("5.0");
        BigDecimal margin = new BigDecimal("1.5");

        Loan loan = new Loan(null, start, end, amount, currency, baseRate, margin);

        assertNotNull(loan.id());
        assertEquals(start, loan.startDate());
        assertEquals(end, loan.endDate());
        assertEquals(amount, loan.amount());
        assertEquals(currency, loan.currency());
        assertEquals(baseRate, loan.baseInterestRatePercent());
        assertEquals(margin, loan.marginPercent());
    }

    @Test
    void constructor_withProvidedId_usesProvidedId() {
        UUID id = UUID.randomUUID();
        Loan loan = new Loan(id, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1"));

        assertEquals(id, loan.id());
    }

    @Test
    void constructor_nullStartDate_throwsException() {
        assertThrows(NullPointerException.class, () ->
                new Loan(null, null, LocalDate.of(2024, 1, 2),
                        new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1")));
    }

    @Test
    void constructor_nullEndDate_throwsException() {
        assertThrows(NullPointerException.class, () ->
                new Loan(null, LocalDate.of(2024, 1, 1), null,
                        new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "-100"})
    void constructor_nonPositiveAmount_throwsException(String amountStr) {
        assertThrows(IllegalArgumentException.class, () ->
                new Loan(null, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                        new BigDecimal(amountStr), "USD", new BigDecimal("5"), new BigDecimal("1")));
    }

    @Test
    void constructor_nullAmount_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Loan(null, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                        null, "USD", new BigDecimal("5"), new BigDecimal("1")));
    }

    @Test
    void constructor_nullCurrency_throwsException() {
        assertThrows(NullPointerException.class, () ->
                new Loan(null, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                        new BigDecimal("1000"), null, new BigDecimal("5"), new BigDecimal("1")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "-0.1"})
    void constructor_negativeBaseRate_throwsException(String rateStr) {
        assertThrows(IllegalArgumentException.class, () ->
                new Loan(null, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                        new BigDecimal("1000"), "USD", new BigDecimal(rateStr), new BigDecimal("1")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "-0.1"})
    void constructor_negativeMargin_throwsException(String marginStr) {
        assertThrows(IllegalArgumentException.class, () ->
                new Loan(null, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                        new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal(marginStr)));
    }

    @Test
    void constructor_endDateBeforeStartDate_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Loan(null, LocalDate.of(2024, 1, 2), LocalDate.of(2024, 1, 1),
                        new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1")));
    }

    @Test
    void constructor_sameDayLoan_succeeds() {
        LocalDate date = LocalDate.of(2024, 1, 1);
        assertDoesNotThrow(() ->
                new Loan(null, date, date, new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1")));
    }

    @Test
    void getTotalInterestRatePercent_returnsSum() {
        Loan loan = new Loan(null, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                new BigDecimal("1000"), "USD", new BigDecimal("5.5"), new BigDecimal("1.5"));

        assertEquals(new BigDecimal("7.0"), loan.getTotalInterestRatePercent());
    }

    @Test
    void withUpdatedTerms_allParameters_createsNewLoanWithUpdates() {
        UUID id = UUID.randomUUID();
        Loan original = new Loan(id, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1"));

        LocalDate newStart = LocalDate.of(2024, 2, 1);
        LocalDate newEnd = LocalDate.of(2024, 2, 10);
        BigDecimal newAmount = new BigDecimal("2000");
        BigDecimal newBaseRate = new BigDecimal("6");
        BigDecimal newMargin = new BigDecimal("2");

        Loan updated = original.withUpdatedTerms(newStart, newEnd, newAmount, newBaseRate, newMargin);

        assertEquals(id, updated.id()); // ID preserved
        assertEquals(newStart, updated.startDate());
        assertEquals(newEnd, updated.endDate());
        assertEquals(newAmount, updated.amount());
        assertEquals("USD", updated.currency()); // Currency preserved
        assertEquals(newBaseRate, updated.baseInterestRatePercent());
        assertEquals(newMargin, updated.marginPercent());
    }

    @Test
    void withUpdatedTerms_nullParameters_keepsOriginalValues() {
        UUID id = UUID.randomUUID();
        Loan original = new Loan(id, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1"));

        Loan updated = original.withUpdatedTerms(null, null, null, null, null);

        assertEquals(original.id(), updated.id());
        assertEquals(original.startDate(), updated.startDate());
        assertEquals(original.endDate(), updated.endDate());
        assertEquals(original.amount(), updated.amount());
        assertEquals(original.currency(), updated.currency());
        assertEquals(original.baseInterestRatePercent(), updated.baseInterestRatePercent());
        assertEquals(original.marginPercent(), updated.marginPercent());
    }

    @Test
    void toString_containsAllFields() {
        UUID id = UUID.randomUUID();
        Loan loan = new Loan(id, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2),
                new BigDecimal("1000"), "USD", new BigDecimal("5"), new BigDecimal("1"));

        String result = loan.toString();

        assertTrue(result.contains(id.toString()));
        assertTrue(result.contains("2024-01-01"));
        assertTrue(result.contains("2024-01-02"));
        assertTrue(result.contains("1000"));
        assertTrue(result.contains("USD"));
        assertTrue(result.contains("5"));
        assertTrue(result.contains("1"));
    }
}
