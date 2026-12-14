package com.parkinglot.strategy;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

public class HourlyFeeStrategy implements FeeCalculationStrategy {

    @Override
    public BigDecimal calculateFee(LocalDateTime entryTime, LocalDateTime exitTime, BigDecimal hourlyRate) {
        long billableHours = calculateBillableHours(entryTime, exitTime);
        return hourlyRate.multiply(BigDecimal.valueOf(billableHours));
    }

    @Override
    public long calculateBillableHours(LocalDateTime entryTime, LocalDateTime exitTime) {
        if (exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException("Exit time cannot be earlier than entry time.");
        }

        Duration parkedDuration = Duration.between(entryTime, exitTime);
        long totalMinutes = parkedDuration.toMinutes();

        if (totalMinutes <= 0) {
            return 1L;
        }

        long fullHours = totalMinutes / 60;
        long remainderMinutes = totalMinutes % 60;
        long billableHours = (remainderMinutes > 0) ? fullHours + 1 : fullHours;

        return Math.max(billableHours, 1L);
    }
}
