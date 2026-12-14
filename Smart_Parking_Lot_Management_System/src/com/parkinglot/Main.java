package com.parkinglot;

import com.parkinglot.config.ParkingLotConfig;
import com.parkinglot.model.ParkingLot;
import com.parkinglot.service.ParkingService;
import com.parkinglot.service.ReportService;
import com.parkinglot.strategy.FeeCalculationStrategy;
import com.parkinglot.strategy.FirstAvailableSpotStrategy;
import com.parkinglot.strategy.HourlyFeeStrategy;
import com.parkinglot.strategy.ParkingAllocationStrategy;
import com.parkinglot.ui.ConsoleUI;

public class Main {

    public static void main(String[] args) {
        ParkingLot parkingLot = ParkingLotConfig.buildDefaultParkingLot();

        ParkingAllocationStrategy allocationStrategy = new FirstAvailableSpotStrategy();
        FeeCalculationStrategy feeCalculationStrategy = new HourlyFeeStrategy();

        ParkingService parkingService = new ParkingService(parkingLot, allocationStrategy, feeCalculationStrategy);
        ReportService reportService = new ReportService(parkingService);

        ConsoleUI consoleUI = new ConsoleUI(parkingService, reportService);
        consoleUI.run();
    }
}
