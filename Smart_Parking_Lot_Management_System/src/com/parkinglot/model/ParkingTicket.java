package com.parkinglot.model;

import com.parkinglot.enums.TicketStatus;
import com.parkinglot.enums.VehicleType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ParkingTicket {

    private final String ticketId;
    private final String registrationNumber;
    private final VehicleType vehicleType;
    private final String spotId;
    private final int floorNumber;
    private final LocalDateTime entryTime;
    private final BigDecimal hourlyRate;
    private TicketStatus status;

    public ParkingTicket(String ticketId,
                          String registrationNumber,
                          VehicleType vehicleType,
                          String spotId,
                          int floorNumber,
                          LocalDateTime entryTime,
                          BigDecimal hourlyRate) {
        this.ticketId = ticketId;
        this.registrationNumber = registrationNumber;
        this.vehicleType = vehicleType;
        this.spotId = spotId;
        this.floorNumber = floorNumber;
        this.entryTime = entryTime;
        this.hourlyRate = hourlyRate;
        this.status = TicketStatus.ACTIVE;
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

    public String getSpotId() {
        return spotId;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void close() {
        this.status = TicketStatus.CLOSED;
    }
}
