package org.example.models;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Constants {

    public static final BigDecimal DAYS_PER_YEAR = new BigDecimal("365");
    public static final int SCALE = 6;
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    public static final BigDecimal HUNDRED = new BigDecimal("100");
    public static final BigDecimal ZERO = BigDecimal.ZERO;
}
