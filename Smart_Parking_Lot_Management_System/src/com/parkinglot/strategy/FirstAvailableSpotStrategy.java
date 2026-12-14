package com.parkinglot.strategy;

import com.parkinglot.enums.SpotType;
import com.parkinglot.model.ParkingFloor;
import com.parkinglot.model.ParkingLot;
import com.parkinglot.model.ParkingSpot;

import java.util.Optional;

public class FirstAvailableSpotStrategy implements ParkingAllocationStrategy {

    @Override
    public Optional<ParkingSpot> findSpot(ParkingLot parkingLot, SpotType requiredType) {
        for (ParkingFloor floor : parkingLot.getFloors()) {
            for (ParkingSpot spot : floor.getSpots()) {
                if (!spot.isOccupied() && spot.isCompatibleWith(requiredType)) {
                    return Optional.of(spot);
                }
            }
        }
        return Optional.empty();
    }
}
