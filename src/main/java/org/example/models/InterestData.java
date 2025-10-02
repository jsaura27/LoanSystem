package org.example.models;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public record InterestData(UUID loanId, List<DailyAccrual> dailyAccruals, BigDecimal totalInterestBase,
                           BigDecimal totalInterestAccrued) {

    public InterestData(UUID loanId, List<DailyAccrual> dailyAccruals, BigDecimal totalInterestBase, BigDecimal totalInterestAccrued) {
        this.loanId = loanId;
        this.dailyAccruals = List.copyOf(dailyAccruals);
        this.totalInterestBase = totalInterestBase;
        this.totalInterestAccrued = totalInterestAccrued;
    }

    @Override
    public List<DailyAccrual> dailyAccruals() {
        return Collections.unmodifiableList(dailyAccruals);
    }

    @Override
    public String toString() {
        return "InterestData{" +
                "loanId=" + loanId +
                ", days=" + dailyAccruals.size() +
                ", totalInterestBase=" + totalInterestBase +
                ", totalInterestAccrued=" + totalInterestAccrued +
                '}';
    }
}
