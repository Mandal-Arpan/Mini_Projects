package com.parkinglot.strategy;

import com.parkinglot.enums.SpotType;
import com.parkinglot.model.ParkingLot;
import com.parkinglot.model.ParkingSpot;

import java.util.Optional;

public interface ParkingAllocationStrategy {

    Optional<ParkingSpot> findSpot(ParkingLot parkingLot, SpotType requiredType);
}
