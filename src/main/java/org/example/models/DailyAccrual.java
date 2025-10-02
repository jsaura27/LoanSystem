package org.example.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyAccrual(
        LocalDate accrualDate,
        int daysElapsed,
        BigDecimal dailyInterestBase,
        BigDecimal dailyInterestAccrued
) {}
