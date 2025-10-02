package org.example.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import static org.example.models.Constants.*;
import static org.example.models.Constants.DAYS_PER_YEAR;
import static org.example.models.Constants.ROUNDING;
import static org.example.models.Constants.SCALE;

public record Loan(UUID id, LocalDate startDate, LocalDate endDate, BigDecimal amount, String currency,
                   BigDecimal baseInterestRatePercent, BigDecimal marginPercent) {

    public Loan(UUID id, LocalDate startDate, LocalDate endDate, BigDecimal amount, String currency, BigDecimal baseInterestRatePercent, BigDecimal marginPercent) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.startDate = Objects.requireNonNull(startDate, "startDate");
        this.endDate = Objects.requireNonNull(endDate, "endDate");
        this.amount = properAmount(amount, "amount");
        this.currency = Objects.requireNonNull(currency, "currency");
        this.baseInterestRatePercent = properAmount(baseInterestRatePercent, "baseInterestRatePercent");
        this.marginPercent = properAmount(marginPercent, "marginPercent");
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate must be on/after startDate");
        }
    }

    private static BigDecimal properAmount(BigDecimal amount, String text) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(text + " must be > 0");
        }
        return amount;
    }

    private static BigDecimal dailyRateOfInterestRate(BigDecimal interestRate) {
        return interestRate.divide(HUNDRED, SCALE, ROUNDING)
                .divide(DAYS_PER_YEAR, SCALE, ROUNDING);
    }

    public BigDecimal getTotalInterestRatePercent() {
        return baseInterestRatePercent.add(marginPercent);
    }

    public Loan withUpdatedTerms(LocalDate newStart, LocalDate newEnd, BigDecimal newAmount, BigDecimal newBaseRate, BigDecimal newMargin) {
        return new Loan(id,
                newStart == null ? startDate : newStart,
                newEnd == null ? endDate : newEnd,
                newAmount == null ? amount : newAmount,
                currency,
                newBaseRate == null ? baseInterestRatePercent : newBaseRate,
                newMargin == null ? marginPercent : newMargin);
    }

    @Override
    public String toString() {
        return String.format("ID: %s | %s to %s | Amount: %s %s | Base: %s%% | Margin: %s%%",
                id,
                startDate,
                endDate,
                amount,
                currency,
                baseInterestRatePercent,
                marginPercent);

    }
}
