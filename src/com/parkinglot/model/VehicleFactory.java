package com.parkinglot.model;

import com.parkinglot.enums.VehicleType;

public final class VehicleFactory {

    private VehicleFactory() {

    }

    public static Vehicle createVehicle(VehicleType vehicleType, String registrationNumber) {
        switch (vehicleType) {
            case BIKE:
                return new Bike(registrationNumber);
            case CAR:
                return new Car(registrationNumber);
            case TRUCK:
                return new Truck(registrationNumber);
            default:
                throw new IllegalArgumentException("Unsupported vehicle type: " + vehicleType);
        }
    }
}
