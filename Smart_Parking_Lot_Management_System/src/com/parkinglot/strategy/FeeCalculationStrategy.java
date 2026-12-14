package com.parkinglot.strategy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface FeeCalculationStrategy {

    BigDecimal calculateFee(LocalDateTime entryTime, LocalDateTime exitTime, BigDecimal hourlyRate);

    long calculateBillableHours(LocalDateTime entryTime, LocalDateTime exitTime);
}
