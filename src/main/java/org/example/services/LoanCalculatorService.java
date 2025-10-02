package org.example.services;

import org.example.models.DailyAccrual;
import org.example.models.InterestData;
import org.example.models.Loan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.example.models.Constants.*;

public class LoanCalculatorService {

    public InterestData calculateInterest(Loan loan) {
        if (loan == null) {
            throw new IllegalArgumentException("Loan cannot be null");
        }

        List<DailyAccrual> dailyAccruals = new ArrayList<>();
        BigDecimal totalInterestBase = ZERO;
        BigDecimal totalInterestAccrued = ZERO;

        BigDecimal dailyBaseRate = loan.baseInterestRatePercent()
                .divide(HUNDRED, SCALE, ROUNDING)
                .divide(DAYS_PER_YEAR, SCALE, ROUNDING);

        BigDecimal dailyTotalRate = loan.getTotalInterestRatePercent()
                .divide(HUNDRED, SCALE, ROUNDING)
                .divide(DAYS_PER_YEAR, SCALE, ROUNDING);

        LocalDate currentDate = loan.startDate();

        while (!currentDate.isAfter(loan.endDate())) {
            int daysElapsed = (int) ChronoUnit.DAYS.between(loan.startDate(), currentDate);

            BigDecimal dailyInterestBase = loan.amount()
                    .multiply(dailyBaseRate)
                    .setScale(2, ROUNDING);

            BigDecimal dailyInterestAccrued = loan.amount()
                    .multiply(dailyTotalRate)
                    .setScale(2, ROUNDING);

            dailyAccruals.add(new DailyAccrual(
                    currentDate,
                    daysElapsed,
                    dailyInterestBase,
                    dailyInterestAccrued
            ));

            totalInterestBase = totalInterestBase.add(dailyInterestBase);
            totalInterestAccrued = totalInterestAccrued.add(dailyInterestAccrued);

            currentDate = currentDate.plusDays(1);
        }

        return new InterestData(
                loan.id(),
                dailyAccruals,
                totalInterestBase.setScale(2, ROUNDING),
                totalInterestAccrued.setScale(2, ROUNDING)
        );
    }
}
