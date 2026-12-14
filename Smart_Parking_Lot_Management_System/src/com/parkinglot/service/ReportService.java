package com.parkinglot.service;

import com.parkinglot.enums.SpotType;
import com.parkinglot.enums.VehicleType;
import com.parkinglot.model.ParkingFloor;
import com.parkinglot.model.ParkingLot;
import com.parkinglot.model.ParkingReceipt;
import com.parkinglot.model.ParkingSpot;
import com.parkinglot.model.ParkingTicket;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ReportService {

    private final ParkingService parkingService;

    public ReportService(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    public static class AvailabilitySummary {
        public final SpotType spotType;
        public final int total;
        public final int occupied;
        public final int available;

        AvailabilitySummary(SpotType spotType, int total, int occupied) {
            this.spotType = spotType;
            this.total = total;
            this.occupied = occupied;
            this.available = total - occupied;
        }
    }

    public Map<SpotType, AvailabilitySummary> getAvailabilityByType() {
        ParkingLot parkingLot = parkingService.getParkingLot();
        Map<SpotType, Integer> totalByType = new EnumMap<>(SpotType.class);
        Map<SpotType, Integer> occupiedByType = new EnumMap<>(SpotType.class);

        for (SpotType type : SpotType.values()) {
            totalByType.put(type, 0);
            occupiedByType.put(type, 0);
        }

        for (ParkingFloor floor : parkingLot.getFloors()) {
            for (ParkingSpot spot : floor.getSpots()) {
                totalByType.merge(spot.getSpotType(), 1, Integer::sum);
                if (spot.isOccupied()) {
                    occupiedByType.merge(spot.getSpotType(), 1, Integer::sum);
                }
            }
        }

        Map<SpotType, AvailabilitySummary> result = new EnumMap<>(SpotType.class);
        for (SpotType type : SpotType.values()) {
            result.put(type, new AvailabilitySummary(type, totalByType.get(type), occupiedByType.get(type)));
        }
        return result;
    }

    public int getTotalSpots() {
        return parkingService.getParkingLot().getTotalSpotCount();
    }

    public int getOccupiedSpots() {
        return (int) parkingService.getParkingLot().getFloors().stream()
                .flatMap(floor -> floor.getSpots().stream())
                .filter(ParkingSpot::isOccupied)
                .count();
    }

    public double getOccupancyPercentage() {
        int total = getTotalSpots();
        if (total == 0) {
            return 0.0;
        }
        return (getOccupiedSpots() * 100.0) / total;
    }

    public List<ParkingTicket> getCurrentlyParkedVehicles() {
        return parkingService.getActiveTickets();
    }

    public List<ParkingReceipt> getParkingHistory() {
        return parkingService.getParkingHistory();
    }

    public int getTotalVehiclesServed() {
        return parkingService.getActiveTickets().size() + parkingService.getParkingHistory().size();
    }

    public int getCurrentlyParkedCount() {
        return parkingService.getActiveTickets().size();
    }

    public int getCompletedTransactionCount() {
        return parkingService.getParkingHistory().size();
    }

    public BigDecimal getTotalRevenue() {
        return parkingService.getParkingHistory().stream()
                .map(ParkingReceipt::getTotalFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<VehicleType, BigDecimal> getRevenueByVehicleType() {
        Map<VehicleType, BigDecimal> revenueByType = new EnumMap<>(VehicleType.class);
        for (VehicleType type : VehicleType.values()) {
            revenueByType.put(type, BigDecimal.ZERO);
        }
        for (ParkingReceipt receipt : parkingService.getParkingHistory()) {
            revenueByType.merge(receipt.getVehicleType(), receipt.getTotalFee(), BigDecimal::add);
        }
        return revenueByType;
    }

    public BigDecimal getOccupancyPercentageRounded() {
        return BigDecimal.valueOf(getOccupancyPercentage()).setScale(2, RoundingMode.HALF_UP);
    }
}
