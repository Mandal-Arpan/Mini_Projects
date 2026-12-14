package com.parkinglot.service;

import com.parkinglot.enums.VehicleType;
import com.parkinglot.exception.InvalidTicketException;
import com.parkinglot.exception.ParkingFullException;
import com.parkinglot.exception.VehicleAlreadyParkedException;
import com.parkinglot.exception.VehicleNotFoundException;
import com.parkinglot.model.ParkingLot;
import com.parkinglot.model.ParkingReceipt;
import com.parkinglot.model.ParkingSpot;
import com.parkinglot.model.ParkingTicket;
import com.parkinglot.model.Vehicle;
import com.parkinglot.model.VehicleFactory;
import com.parkinglot.strategy.FeeCalculationStrategy;
import com.parkinglot.strategy.ParkingAllocationStrategy;
import com.parkinglot.util.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ParkingService {

    private final ParkingLot parkingLot;
    private final ParkingAllocationStrategy allocationStrategy;
    private final FeeCalculationStrategy feeCalculationStrategy;

    private final Map<String, ParkingTicket> activeTicketsById = new HashMap<>();

    private final Map<String, String> activeTicketIdByRegistration = new HashMap<>();

    private final List<ParkingReceipt> parkingHistory = new ArrayList<>();

    private int ticketSequence = 0;

    public ParkingService(ParkingLot parkingLot,
                           ParkingAllocationStrategy allocationStrategy,
                           FeeCalculationStrategy feeCalculationStrategy) {
        this.parkingLot = parkingLot;
        this.allocationStrategy = allocationStrategy;
        this.feeCalculationStrategy = feeCalculationStrategy;
    }

    public ParkingTicket parkVehicle(String rawRegistrationNumber, VehicleType vehicleType, LocalDateTime entryTime)
            throws VehicleAlreadyParkedException, ParkingFullException {

        if (!InputValidator.isValidRegistrationNumber(rawRegistrationNumber)) {
            throw new IllegalArgumentException("Registration number cannot be empty or contain spaces.");
        }
        String registrationNumber = InputValidator.normalizeRegistrationNumber(rawRegistrationNumber);

        if (activeTicketIdByRegistration.containsKey(registrationNumber)) {
            throw new VehicleAlreadyParkedException(
                    "Vehicle " + registrationNumber + " is already parked.");
        }

        Vehicle vehicle = VehicleFactory.createVehicle(vehicleType, registrationNumber);

        Optional<ParkingSpot> allocatedSpot = allocationStrategy.findSpot(parkingLot, vehicle.getSpotType());
        if (allocatedSpot.isEmpty()) {
            throw new ParkingFullException(
                    "No available " + vehicleType + " spot. Parking is full for this vehicle type.");
        }

        ParkingSpot spot = allocatedSpot.get();
        spot.occupy();

        String ticketId = generateTicketId();
        BigDecimal hourlyRate = com.parkinglot.config.ParkingLotConfig.getHourlyRate(vehicleType);

        ParkingTicket ticket = new ParkingTicket(
                ticketId, registrationNumber, vehicleType,
                spot.getSpotId(), spot.getFloorNumber(), entryTime, hourlyRate);

        activeTicketsById.put(ticketId, ticket);
        activeTicketIdByRegistration.put(registrationNumber, ticketId);

        return ticket;
    }

    public ParkingReceipt exitVehicle(String ticketId, LocalDateTime exitTime) throws InvalidTicketException {
        if (ticketId == null || ticketId.trim().isEmpty()) {
            throw new InvalidTicketException("Ticket ID cannot be empty.");
        }

        ParkingTicket ticket = activeTicketsById.get(ticketId.trim());
        if (ticket == null) {
            throw new InvalidTicketException("Ticket " + ticketId + " is invalid or already closed.");
        }

        long billableHours = feeCalculationStrategy.calculateBillableHours(ticket.getEntryTime(), exitTime);
        BigDecimal totalFee = feeCalculationStrategy.calculateFee(
                ticket.getEntryTime(), exitTime, ticket.getHourlyRate());

        releaseSpot(ticket);

        ticket.close();
        activeTicketsById.remove(ticketId);
        activeTicketIdByRegistration.remove(ticket.getRegistrationNumber());

        ParkingReceipt receipt = new ParkingReceipt(
                ticket.getTicketId(), ticket.getRegistrationNumber(), ticket.getVehicleType(),
                ticket.getEntryTime(), exitTime, billableHours, ticket.getHourlyRate(), totalFee);

        parkingHistory.add(receipt);
        return receipt;
    }

    public ParkingTicket findActiveTicketByRegistration(String rawRegistrationNumber) throws VehicleNotFoundException {
        String registrationNumber = InputValidator.normalizeRegistrationNumber(rawRegistrationNumber);
        String ticketId = activeTicketIdByRegistration.get(registrationNumber);
        if (ticketId == null) {
            throw new VehicleNotFoundException("No parked vehicle found with registration " + registrationNumber);
        }
        return activeTicketsById.get(ticketId);
    }

    public String peekSpotId(String ticketId) throws InvalidTicketException {
        ParkingTicket ticket = activeTicketsById.get(ticketId == null ? null : ticketId.trim());
        if (ticket == null) {
            throw new InvalidTicketException("Ticket " + ticketId + " is invalid or already closed.");
        }
        return ticket.getSpotId();
    }

    public List<ParkingTicket> getActiveTickets() {
        return new ArrayList<>(activeTicketsById.values());
    }

    public List<ParkingReceipt> getParkingHistory() {
        return parkingHistory;
    }

    public ParkingLot getParkingLot() {
        return parkingLot;
    }

    private void releaseSpot(ParkingTicket ticket) {
        for (var floor : parkingLot.getFloors()) {
            if (floor.getFloorNumber() != ticket.getFloorNumber()) {
                continue;
            }
            for (ParkingSpot spot : floor.getSpots()) {
                if (spot.getSpotId().equals(ticket.getSpotId())) {
                    spot.release();
                    return;
                }
            }
        }
    }

    private String generateTicketId() {
        ticketSequence++;
        return String.format("TKT-%04d", ticketSequence);
    }
}
