package com.parkinglot.model;

import com.parkinglot.enums.VehicleType;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

public class ParkingReceipt {

    private final String ticketId;
    private final String registrationNumber;
    private final VehicleType vehicleType;
    private final LocalDateTime entryTime;
    private final LocalDateTime exitTime;
    private final long billableHours;
    private final BigDecimal hourlyRate;
    private final BigDecimal totalFee;

    public ParkingReceipt(String ticketId,
                           String registrationNumber,
                           VehicleType vehicleType,
                           LocalDateTime entryTime,
                           LocalDateTime exitTime,
                           long billableHours,
                           BigDecimal hourlyRate,
                           BigDecimal totalFee) {
        this.ticketId = ticketId;
        this.registrationNumber = registrationNumber;
        this.vehicleType = vehicleType;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.billableHours = billableHours;
        this.hourlyRate = hourlyRate;
        this.totalFee = totalFee;
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public long getBillableHours() {
        return billableHours;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public BigDecimal getTotalFee() {
        return totalFee;
    }

    public Duration getParkedDuration() {
        return Duration.between(entryTime, exitTime);
    }
}
