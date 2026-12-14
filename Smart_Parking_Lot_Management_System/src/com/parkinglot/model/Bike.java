package com.parkinglot.model;

import com.parkinglot.enums.SpotType;
import com.parkinglot.enums.VehicleType;

public class Bike extends Vehicle {

    public Bike(String registrationNumber) {
        super(registrationNumber);
    }

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.BIKE;
    }

    @Override
    public SpotType getSpotType() {
        return SpotType.BIKE;
    }
}
