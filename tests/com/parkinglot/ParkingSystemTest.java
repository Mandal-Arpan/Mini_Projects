package com.parkinglot;

import com.parkinglot.config.ParkingLotConfig;
import com.parkinglot.enums.VehicleType;
import com.parkinglot.exception.InvalidTicketException;
import com.parkinglot.exception.ParkingFullException;
import com.parkinglot.exception.VehicleAlreadyParkedException;
import com.parkinglot.exception.VehicleNotFoundException;
import com.parkinglot.model.ParkingLot;
import com.parkinglot.model.ParkingReceipt;
import com.parkinglot.model.ParkingTicket;
import com.parkinglot.service.ParkingService;
import com.parkinglot.service.ReportService;
import com.parkinglot.strategy.FirstAvailableSpotStrategy;
import com.parkinglot.strategy.HourlyFeeStrategy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ParkingSystemTest {

    private static int passed = 0;
    private static int failed = 0;
    private static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) {
        run("Park a bike successfully", ParkingSystemTest::testParkBikeSuccessfully);
        run("Park a car successfully", ParkingSystemTest::testParkCarSuccessfully);
        run("Park a truck successfully", ParkingSystemTest::testParkTruckSuccessfully);
        run("Prevent duplicate vehicle entry", ParkingSystemTest::testPreventDuplicateVehicleEntry);
        run("Allocate the lowest available compatible spot", ParkingSystemTest::testAllocatesLowestAvailableSpot);
        run("Reject entry when compatible spots are full", ParkingSystemTest::testRejectEntryWhenFull);
        run("Generate unique ticket IDs", ParkingSystemTest::testUniqueTicketIds);
        run("Search vehicle by registration number", ParkingSystemTest::testSearchVehicleByRegistration);
        run("Reject an invalid ticket", ParkingSystemTest::testRejectInvalidTicket);
        run("Calculate minimum one-hour fee", ParkingSystemTest::testMinimumOneHourFee);
        run("Calculate fee for exactly one hour", ParkingSystemTest::testFeeForExactlyOneHour);
        run("Calculate fee for one hour and one minute", ParkingSystemTest::testFeeForOneHourOneMinute);
        run("Release spot after vehicle exit", ParkingSystemTest::testReleaseSpotAfterExit);
        run("Reuse a released parking spot", ParkingSystemTest::testReuseReleasedSpot);
        run("Prevent duplicate checkout", ParkingSystemTest::testPreventDuplicateCheckout);
        run("Update parking availability correctly", ParkingSystemTest::testAvailabilityUpdatesCorrectly);
        run("Update revenue correctly", ParkingSystemTest::testRevenueUpdatesCorrectly);
        run("Maintain completed parking history", ParkingSystemTest::testParkingHistoryMaintained);
        run("Reject empty registration number", ParkingSystemTest::testRejectEmptyRegistrationNumber);
        run("Normalize lowercase registration number", ParkingSystemTest::testNormalizeLowercaseRegistration);
        run("Reject exit time earlier than entry time", ParkingSystemTest::testRejectExitBeforeEntry);
        run("Empty parking history reports correctly", ParkingSystemTest::testEmptyParkingHistory);

        System.out.println();
        System.out.println("=====================================");
        System.out.println("TEST SUMMARY: " + passed + " passed, " + failed + " failed (" + (passed + failed) + " total)");
        System.out.println("=====================================");

        if (failed > 0) {
            System.out.println("\nFailed tests:");
            for (String failure : failures) {
                System.out.println("  - " + failure);
            }
            System.exit(1);
        }
    }

    static void testParkBikeSuccessfully() throws Exception {
        ParkingService service = newService();
        ParkingTicket ticket = service.parkVehicle("KA01AB1111", VehicleType.BIKE, fixedTime(10, 0));
        assertEquals(VehicleType.BIKE, ticket.getVehicleType(), "vehicle type");
        assertTrue(ticket.getSpotId().contains("B"), "bike spot ID should reference a B spot");
    }

    static void testParkCarSuccessfully() throws Exception {
        ParkingService service = newService();
        ParkingTicket ticket = service.parkVehicle("WB68A1234", VehicleType.CAR, fixedTime(10, 0));
        assertEquals("F1-C01", ticket.getSpotId(), "first car should get F1-C01");
    }

    static void testParkTruckSuccessfully() throws Exception {
        ParkingService service = newService();
        ParkingTicket ticket = service.parkVehicle("TN01XY9999", VehicleType.TRUCK, fixedTime(10, 0));
        assertEquals("F1-T01", ticket.getSpotId(), "first truck should get F1-T01");
    }

    static void testPreventDuplicateVehicleEntry() throws Exception {
        ParkingService service = newService();
        service.parkVehicle("KA01AB1111", VehicleType.CAR, fixedTime(10, 0));
        assertThrows(VehicleAlreadyParkedException.class,
                () -> service.parkVehicle("KA01AB1111", VehicleType.CAR, fixedTime(10, 5)),
                "parking the same vehicle twice should fail");
    }

    static void testAllocatesLowestAvailableSpot() throws Exception {
        ParkingService service = newService();

        for (int i = 1; i <= 5; i++) {
            service.parkVehicle("CAR" + i, VehicleType.CAR, fixedTime(10, 0));
        }
        ParkingTicket ticket = service.parkVehicle("CAR6", VehicleType.CAR, fixedTime(10, 0));
        assertEquals("F2-C01", ticket.getSpotId(), "6th car should overflow to floor 2");
    }

    static void testRejectEntryWhenFull() throws Exception {
        ParkingService service = newService();

        for (int i = 1; i <= 6; i++) {
            service.parkVehicle("TRK" + i, VehicleType.TRUCK, fixedTime(10, 0));
        }
        assertThrows(ParkingFullException.class,
                () -> service.parkVehicle("TRK7", VehicleType.TRUCK, fixedTime(10, 0)),
                "7th truck should be rejected, parking full for trucks");
    }

    static void testUniqueTicketIds() throws Exception {
        ParkingService service = newService();
        ParkingTicket t1 = service.parkVehicle("CAR1", VehicleType.CAR, fixedTime(10, 0));
        ParkingTicket t2 = service.parkVehicle("CAR2", VehicleType.CAR, fixedTime(10, 0));
        assertTrue(!t1.getTicketId().equals(t2.getTicketId()), "ticket IDs must be unique");
        assertEquals("TKT-0001", t1.getTicketId(), "first ticket ID");
        assertEquals("TKT-0002", t2.getTicketId(), "second ticket ID");
    }

    static void testSearchVehicleByRegistration() throws Exception {
        ParkingService service = newService();
        service.parkVehicle("WB68A1234", VehicleType.CAR, fixedTime(10, 0));
        ParkingTicket found = service.findActiveTicketByRegistration("wb68a1234");
        assertEquals("WB68A1234", found.getRegistrationNumber(), "search should find vehicle regardless of case");

        ParkingService service2 = newService();
        assertThrows(VehicleNotFoundException.class,
                () -> service2.findActiveTicketByRegistration("GHOST123"),
                "searching for a vehicle that was never parked should fail");
    }

    static void testRejectInvalidTicket() throws Exception {
        ParkingService service = newService();
        assertThrows(InvalidTicketException.class,
                () -> service.exitVehicle("TKT-9999", fixedTime(11, 0)),
                "exiting with an unknown ticket ID should fail");
    }

    static void testMinimumOneHourFee() throws Exception {
        HourlyFeeStrategy strategy = new HourlyFeeStrategy();
        LocalDateTime entry = fixedTime(10, 0);
        LocalDateTime exit = fixedTime(10, 0);
        long hours = strategy.calculateBillableHours(entry, exit);
        assertEquals(1L, hours, "immediate exit should still charge minimum one hour");
    }

    static void testFeeForExactlyOneHour() throws Exception {
        HourlyFeeStrategy strategy = new HourlyFeeStrategy();
        long hours = strategy.calculateBillableHours(fixedTime(10, 0), fixedTime(11, 0));
        assertEquals(1L, hours, "exactly 60 minutes should bill 1 hour");
        BigDecimal fee = strategy.calculateFee(fixedTime(10, 0), fixedTime(11, 0), new BigDecimal("40"));
        assertEquals(0, fee.compareTo(new BigDecimal("40")), "fee for exactly 1 hour at Rs.40/hr");
    }

    static void testFeeForOneHourOneMinute() throws Exception {
        HourlyFeeStrategy strategy = new HourlyFeeStrategy();
        long hours = strategy.calculateBillableHours(fixedTime(10, 0), fixedTime(11, 1));
        assertEquals(2L, hours, "61 minutes should round up to 2 billable hours");
        BigDecimal fee = strategy.calculateFee(fixedTime(10, 0), fixedTime(11, 1), new BigDecimal("40"));
        assertEquals(0, fee.compareTo(new BigDecimal("80")), "fee for 61 minutes at Rs.40/hr");
    }

    static void testReleaseSpotAfterExit() throws Exception {
        ParkingService service = newService();
        ReportService report = new ReportService(service);
        ParkingTicket ticket = service.parkVehicle("WB68A1234", VehicleType.CAR, fixedTime(10, 0));
        assertEquals(1, report.getOccupiedSpots(), "one spot occupied after parking");

        service.exitVehicle(ticket.getTicketId(), fixedTime(11, 0));
        assertEquals(0, report.getOccupiedSpots(), "spot should be released after exit");
    }

    static void testReuseReleasedSpot() throws Exception {
        ParkingService service = newService();
        ParkingTicket first = service.parkVehicle("CAR1", VehicleType.CAR, fixedTime(10, 0));
        String firstSpot = first.getSpotId();
        service.exitVehicle(first.getTicketId(), fixedTime(11, 0));

        ParkingTicket second = service.parkVehicle("CAR2", VehicleType.CAR, fixedTime(11, 5));
        assertEquals(firstSpot, second.getSpotId(), "released spot should be reused by next vehicle needing it");
    }

    static void testPreventDuplicateCheckout() throws Exception {
        ParkingService service = newService();
        ParkingTicket ticket = service.parkVehicle("WB68A1234", VehicleType.CAR, fixedTime(10, 0));
        service.exitVehicle(ticket.getTicketId(), fixedTime(11, 0));

        assertThrows(InvalidTicketException.class,
                () -> service.exitVehicle(ticket.getTicketId(), fixedTime(11, 30)),
                "checking out the same ticket twice should fail");
    }

    static void testAvailabilityUpdatesCorrectly() throws Exception {
        ParkingService service = newService();
        ReportService report = new ReportService(service);
        assertEquals(36, report.getTotalSpots(), "total spots should be 36");
        assertEquals(0, report.getOccupiedSpots(), "no spots occupied initially");

        service.parkVehicle("CAR1", VehicleType.CAR, fixedTime(10, 0));
        service.parkVehicle("BIKE1", VehicleType.BIKE, fixedTime(10, 0));
        assertEquals(2, report.getOccupiedSpots(), "two spots occupied after parking two vehicles");
        assertEquals(34, report.getTotalSpots() - report.getOccupiedSpots(), "available spots should decrease");
    }

    static void testRevenueUpdatesCorrectly() throws Exception {
        ParkingService service = newService();
        ReportService report = new ReportService(service);
        assertEquals(0, report.getTotalRevenue().compareTo(BigDecimal.ZERO), "revenue starts at zero");

        ParkingTicket ticket = service.parkVehicle("WB68A1234", VehicleType.CAR, fixedTime(10, 0));
        service.exitVehicle(ticket.getTicketId(), fixedTime(11, 0));

        assertEquals(0, report.getTotalRevenue().compareTo(new BigDecimal("40")), "revenue should reflect completed transaction");
    }

    static void testParkingHistoryMaintained() throws Exception {
        ParkingService service = newService();
        ParkingTicket ticket = service.parkVehicle("WB68A1234", VehicleType.CAR, fixedTime(10, 0));
        service.exitVehicle(ticket.getTicketId(), fixedTime(12, 0));

        List<ParkingReceipt> history = service.getParkingHistory();
        assertEquals(1, history.size(), "history should contain one completed transaction");
        assertEquals("WB68A1234", history.get(0).getRegistrationNumber(), "history entry should match vehicle");
        assertEquals(2L, history.get(0).getBillableHours(), "history entry should record correct billable hours");
    }

    static void testRejectEmptyRegistrationNumber() throws Exception {
        ParkingService service = newService();
        assertThrows(IllegalArgumentException.class,
                () -> service.parkVehicle("   ", VehicleType.CAR, fixedTime(10, 0)),
                "blank registration number should be rejected");
    }

    static void testNormalizeLowercaseRegistration() throws Exception {
        ParkingService service = newService();
        ParkingTicket ticket = service.parkVehicle("wb68a1234", VehicleType.CAR, fixedTime(10, 0));
        assertEquals("WB68A1234", ticket.getRegistrationNumber(), "registration number should be normalized to uppercase");
    }

    static void testRejectExitBeforeEntry() throws Exception {
        HourlyFeeStrategy strategy = new HourlyFeeStrategy();
        assertThrows(IllegalArgumentException.class,
                () -> strategy.calculateBillableHours(fixedTime(12, 0), fixedTime(10, 0)),
                "exit time before entry time should be rejected");
    }

    static void testEmptyParkingHistory() throws Exception {
        ParkingService service = newService();
        ReportService report = new ReportService(service);
        assertTrue(report.getParkingHistory().isEmpty(), "history should be empty with no completed transactions");
        assertEquals(0, report.getTotalRevenue().compareTo(BigDecimal.ZERO), "revenue should be zero with no completed transactions");
    }

    private static ParkingService newService() {
        ParkingLot parkingLot = ParkingLotConfig.buildDefaultParkingLot();
        return new ParkingService(parkingLot, new FirstAvailableSpotStrategy(), new HourlyFeeStrategy());
    }

    private static LocalDateTime fixedTime(int hour, int minute) {
        return LocalDateTime.of(2026, 12, 14, hour, minute);
    }

    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static void assertThrows(Class<? extends Exception> expectedType, ThrowingRunnable action, String message) throws Exception {
        try {
            action.run();
        } catch (Exception e) {
            if (expectedType.isInstance(e)) {
                return;
            }
            throw new AssertionError(message + " — expected " + expectedType.getSimpleName()
                    + " but got " + e.getClass().getSimpleName());
        }
        throw new AssertionError(message + " — expected " + expectedType.getSimpleName() + " but nothing was thrown");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " — expected [" + expected + "] but was [" + actual + "]");
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void run(String testName, ThrowingRunnable test) {
        try {
            test.run();
            passed++;
            System.out.println("[PASS] " + testName);
        } catch (Throwable t) {
            failed++;
            failures.add(testName + " :: " + t.getMessage());
            System.out.println("[FAIL] " + testName + " -> " + t.getMessage());
        }
    }
}
