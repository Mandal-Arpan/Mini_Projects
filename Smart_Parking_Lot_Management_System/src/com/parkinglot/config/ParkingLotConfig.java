package com.parkinglot.config;

import com.parkinglot.enums.SpotType;
import com.parkinglot.enums.VehicleType;
import com.parkinglot.model.ParkingFloor;
import com.parkinglot.model.ParkingLot;
import com.parkinglot.model.ParkingSpot;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

public final class ParkingLotConfig {

    public static final int TOTAL_FLOORS = 3;
    public static final int BIKE_SPOTS_PER_FLOOR = 5;
    public static final int CAR_SPOTS_PER_FLOOR = 5;
    public static final int TRUCK_SPOTS_PER_FLOOR = 2;

    private static final Map<VehicleType, BigDecimal> HOURLY_RATES = new EnumMap<>(VehicleType.class);

    static {
        HOURLY_RATES.put(VehicleType.BIKE, new BigDecimal("20"));
        HOURLY_RATES.put(VehicleType.CAR, new BigDecimal("40"));
        HOURLY_RATES.put(VehicleType.TRUCK, new BigDecimal("80"));
    }

    private ParkingLotConfig() {

    }

    public static BigDecimal getHourlyRate(VehicleType vehicleType) {
        return HOURLY_RATES.get(vehicleType);
    }

    public static ParkingLot buildDefaultParkingLot() {
        ParkingLot parkingLot = new ParkingLot();

        for (int floorNumber = 1; floorNumber <= TOTAL_FLOORS; floorNumber++) {
            ParkingFloor floor = new ParkingFloor(floorNumber);

            addSpots(floor, floorNumber, SpotType.BIKE, "B", BIKE_SPOTS_PER_FLOOR);
            addSpots(floor, floorNumber, SpotType.CAR, "C", CAR_SPOTS_PER_FLOOR);
            addSpots(floor, floorNumber, SpotType.TRUCK, "T", TRUCK_SPOTS_PER_FLOOR);

            parkingLot.addFloor(floor);
        }

        return parkingLot;
    }

    private static void addSpots(ParkingFloor floor, int floorNumber, SpotType spotType,
                                  String prefix, int count) {
        for (int i = 1; i <= count; i++) {
            String spotId = String.format("F%d-%s%02d", floorNumber, prefix, i);
            floor.addSpot(new ParkingSpot(spotId, floorNumber, spotType));
        }
    }
}
