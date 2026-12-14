package com.parkinglot.model;

import com.parkinglot.enums.SpotType;
import com.parkinglot.enums.VehicleType;

public class Truck extends Vehicle {

    public Truck(String registrationNumber) {
        super(registrationNumber);
    }

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.TRUCK;
    }

    @Override
    public SpotType getSpotType() {
        return SpotType.TRUCK;
    }
}
