package com.parkinglot.model;

import com.parkinglot.enums.VehicleType;

public abstract class Vehicle {

    private final String registrationNumber;

    protected Vehicle(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public abstract VehicleType getVehicleType();

    public abstract com.parkinglot.enums.SpotType getSpotType();

    @Override
    public String toString() {
        return getVehicleType() + " [" + registrationNumber + "]";
    }
}
