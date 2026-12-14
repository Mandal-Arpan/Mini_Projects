package com.parkinglot.ui;

import com.parkinglot.enums.VehicleType;
import com.parkinglot.exception.InvalidTicketException;
import com.parkinglot.exception.ParkingFullException;
import com.parkinglot.exception.VehicleAlreadyParkedException;
import com.parkinglot.exception.VehicleNotFoundException;
import com.parkinglot.model.ParkingReceipt;
import com.parkinglot.model.ParkingTicket;
import com.parkinglot.service.ParkingService;
import com.parkinglot.service.ReportService;
import com.parkinglot.util.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleUI {

    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");
    private static final DateTimeFormatter TIME_ONLY_FORMAT = DateTimeFormatter.ofPattern("hh:mm a");

    private final Scanner scanner;
    private final ParkingService parkingService;
    private final ReportService reportService;

    public ConsoleUI(ParkingService parkingService, ReportService reportService) {
        this.scanner = new Scanner(System.in);
        this.parkingService = parkingService;
        this.reportService = reportService;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = InputValidator.parseMenuChoice(readLine("Enter your choice: "));

            switch (choice) {
                case 1:
                    handleParkVehicle();
                    break;
                case 2:
                    handleRemoveVehicle();
                    break;
                case 3:
                    handleViewAvailability();
                    break;
                case 4:
                    handleViewParkedVehicles();
                    break;
                case 5:
                    handleSearchVehicle();
                    break;
                case 6:
                    handleViewParkingHistory();
                    break;
                case 7:
                    handleViewRevenueAndStatistics();
                    break;
                case 8:
                    running = false;
                    System.out.println("\nThank you for using Smart Parking Lot Management System. Goodbye!");
                    break;
                default:
                    System.out.println("\nInvalid choice. Please select an option between 1 and 8.");
            }
        }
        scanner.close();
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("=====================================");
        System.out.println("SMART PARKING LOT MANAGEMENT SYSTEM");
        System.out.println("=====================================");
        System.out.println("1. Park a Vehicle");
        System.out.println("2. Remove a Vehicle");
        System.out.println("3. View Parking Availability");
        System.out.println("4. View Parked Vehicles");
        System.out.println("5. Search Vehicle");
        System.out.println("6. View Parking History");
        System.out.println("7. View Revenue & Statistics");
        System.out.println("8. Exit Application");
    }

    private void handleParkVehicle() {
        VehicleType vehicleType = promptForVehicleType();
        if (vehicleType == null) {
            return;
        }

        String registrationNumber = readLine("Enter registration number: ");

        try {
            LocalDateTime entryTime = LocalDateTime.now();
            ParkingTicket ticket = parkingService.parkVehicle(registrationNumber, vehicleType, entryTime);

            System.out.println("\nVehicle parked successfully!");
            printTicket(ticket);
        } catch (IllegalArgumentException | VehicleAlreadyParkedException | ParkingFullException e) {
            System.out.println("\nError: " + e.getMessage());
        }
    }

    private VehicleType promptForVehicleType() {
        System.out.println("Select vehicle type:");
        System.out.println("1. Bike");
        System.out.println("2. Car");
        System.out.println("3. Truck");
        int choice = InputValidator.parseMenuChoice(readLine("Enter vehicle type: "));

        switch (choice) {
            case 1:
                return VehicleType.BIKE;
            case 2:
                return VehicleType.CAR;
            case 3:
                return VehicleType.TRUCK;
            default:
                System.out.println("Invalid vehicle type selected.");
                return null;
        }
    }

    private void printTicket(ParkingTicket ticket) {
        System.out.println("---------- PARKING TICKET ----------");
        System.out.println("Ticket ID    : " + ticket.getTicketId());
        System.out.println("Vehicle No.  : " + ticket.getRegistrationNumber());
        System.out.println("Vehicle Type : " + ticket.getVehicleType());
        System.out.println("Floor        : " + ticket.getFloorNumber());
        System.out.println("Parking Spot : " + ticket.getSpotId());
        System.out.println("Entry Time   : " + ticket.getEntryTime().format(TIMESTAMP_FORMAT));
        System.out.println("Hourly Rate  : Rs. " + formatMoney(ticket.getHourlyRate()));
        System.out.println("Status       : " + ticket.getStatus());
        System.out.println("------------------------------------");
    }

    private void handleRemoveVehicle() {
        String ticketId = readLine("Enter ticket ID: ");

        try {
            LocalDateTime exitTime = LocalDateTime.now();
            String releasedSpotId = parkingService.peekSpotId(ticketId);
            ParkingReceipt receipt = parkingService.exitVehicle(ticketId, exitTime);

            System.out.println("\nVehicle checked out successfully!");
            printReceipt(receipt);
            System.out.println("Parking spot " + releasedSpotId + " is now available.");
            System.out.println("-------------------------------------");
        } catch (InvalidTicketException e) {
            System.out.println("\nError: " + e.getMessage());
        }
    }

    private void printReceipt(ParkingReceipt receipt) {
        System.out.println("---------- PARKING RECEIPT ----------");
        System.out.println("Ticket ID     : " + receipt.getTicketId());
        System.out.println("Vehicle No.   : " + receipt.getRegistrationNumber());
        System.out.println("Vehicle Type  : " + receipt.getVehicleType());
        System.out.println("Entry Time    : " + receipt.getEntryTime().format(TIME_ONLY_FORMAT));
        System.out.println("Exit Time     : " + receipt.getExitTime().format(TIME_ONLY_FORMAT));
        System.out.println("Duration      : " + formatDuration(receipt));
        System.out.println("Billable Hours: " + receipt.getBillableHours());
        System.out.println("Hourly Rate   : Rs. " + formatMoney(receipt.getHourlyRate()));
        System.out.println("Total Fee     : Rs. " + formatMoney(receipt.getTotalFee()));
        System.out.println("Status        : CLOSED");
    }

    private String formatDuration(ParkingReceipt receipt) {
        long totalMinutes = receipt.getParkedDuration().toMinutes();
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        return hours + " hours " + minutes + " minutes";
    }

    private void handleViewAvailability() {
        System.out.println("\n---------- PARKING AVAILABILITY ----------");
        System.out.printf("%-8s %-8s %-10s %-10s%n", "Type", "Total", "Occupied", "Available");

        reportService.getAvailabilityByType().forEach((type, summary) ->
                System.out.printf("%-8s %-8d %-10d %-10d%n",
                        type, summary.total, summary.occupied, summary.available));

        System.out.println("-------------------------------------------");
        System.out.printf("Total spots   : %d%n", reportService.getTotalSpots());
        System.out.printf("Occupied      : %d%n", reportService.getOccupiedSpots());
        System.out.printf("Available     : %d%n", reportService.getTotalSpots() - reportService.getOccupiedSpots());
        System.out.printf("Occupancy     : %.2f%%%n", reportService.getOccupancyPercentage());
    }

    private void handleViewParkedVehicles() {
        List<ParkingTicket> activeTickets = reportService.getCurrentlyParkedVehicles();

        if (activeTickets.isEmpty()) {
            System.out.println("\nNo vehicles are currently parked.");
            return;
        }

        System.out.println("\n---------- CURRENTLY PARKED VEHICLES ----------");
        System.out.printf("%-10s %-14s %-8s %-10s %-10s %-20s%n",
                "Ticket", "Reg. No.", "Type", "Floor", "Spot", "Entry Time");

        for (ParkingTicket ticket : activeTickets) {
            System.out.printf("%-10s %-14s %-8s %-10d %-10s %-20s%n",
                    ticket.getTicketId(), ticket.getRegistrationNumber(), ticket.getVehicleType(),
                    ticket.getFloorNumber(), ticket.getSpotId(), ticket.getEntryTime().format(TIMESTAMP_FORMAT));
        }
    }

    private void handleSearchVehicle() {
        String registrationNumber = readLine("Enter registration number to search: ");

        try {
            ParkingTicket ticket = parkingService.findActiveTicketByRegistration(registrationNumber);
            System.out.println("\nVehicle found!");
            printTicket(ticket);
        } catch (VehicleNotFoundException e) {
            System.out.println("\n" + e.getMessage());
        }
    }

    private void handleViewParkingHistory() {
        List<ParkingReceipt> history = reportService.getParkingHistory();

        if (history.isEmpty()) {
            System.out.println("\nNo completed parking transactions yet.");
            return;
        }

        System.out.println("\n---------- PARKING HISTORY ----------");
        System.out.printf("%-10s %-14s %-8s %-20s %-20s %-10s %-10s%n",
                "Ticket", "Reg. No.", "Type", "Entry Time", "Exit Time", "Hours", "Fee (Rs.)");

        for (ParkingReceipt receipt : history) {
            System.out.printf("%-10s %-14s %-8s %-20s %-20s %-10d %-10s%n",
                    receipt.getTicketId(), receipt.getRegistrationNumber(), receipt.getVehicleType(),
                    receipt.getEntryTime().format(TIMESTAMP_FORMAT), receipt.getExitTime().format(TIMESTAMP_FORMAT),
                    receipt.getBillableHours(), formatMoney(receipt.getTotalFee()));
        }
    }

    private void handleViewRevenueAndStatistics() {
        System.out.println("\n---------- REVENUE & STATISTICS ----------");
        System.out.println("Total vehicles served        : " + reportService.getTotalVehiclesServed());
        System.out.println("Currently parked vehicles    : " + reportService.getCurrentlyParkedCount());
        System.out.println("Completed transactions       : " + reportService.getCompletedTransactionCount());
        System.out.println("Total parking revenue         : Rs. " + formatMoney(reportService.getTotalRevenue()));
        System.out.println("Overall occupancy             : " + String.format("%.2f%%", reportService.getOccupancyPercentage()));

        System.out.println("\nRevenue by vehicle type:");
        Map<VehicleType, BigDecimal> revenueByType = reportService.getRevenueByVehicleType();
        for (VehicleType type : VehicleType.values()) {
            System.out.println("  " + type + ": Rs. " + formatMoney(revenueByType.get(type)));
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private String formatMoney(BigDecimal amount) {
        return amount.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }
}
