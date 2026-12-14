# Class Diagram

Simplified class relationships. Some attributes and minor dependencies are
omitted for readability — see the source for full detail.

```mermaid
classDiagram
    class Vehicle {
        <<abstract>>
        -String registrationNumber
        +getVehicleType() VehicleType
        +getSpotType() SpotType
    }
    class Bike
    class Car
    class Truck
    Vehicle <|-- Bike
    Vehicle <|-- Car
    Vehicle <|-- Truck

    class VehicleFactory {
        <<utility>>
        +createVehicle(VehicleType, String) Vehicle
    }
    VehicleFactory ..> Vehicle : creates

    class ParkingSpot {
        -String spotId
        -int floorNumber
        -SpotType spotType
        -boolean occupied
        +occupy()
        +release()
        +isCompatibleWith(SpotType) boolean
    }

    class ParkingFloor {
        -int floorNumber
        -List~ParkingSpot~ spots
        +addSpot(ParkingSpot)
        +getSpotsByType(SpotType) List~ParkingSpot~
    }
    ParkingFloor "1" o-- "*" ParkingSpot

    class ParkingLot {
        -List~ParkingFloor~ floors
        +addFloor(ParkingFloor)
        +getTotalSpotCount() int
    }
    ParkingLot "1" o-- "*" ParkingFloor

    class ParkingTicket {
        -String ticketId
        -String registrationNumber
        -VehicleType vehicleType
        -String spotId
        -LocalDateTime entryTime
        -BigDecimal hourlyRate
        -TicketStatus status
        +close()
    }

    class ParkingReceipt {
        -String ticketId
        -LocalDateTime entryTime
        -LocalDateTime exitTime
        -long billableHours
        -BigDecimal totalFee
        +getParkedDuration() Duration
    }

    class ParkingAllocationStrategy {
        <<interface>>
        +findSpot(ParkingLot, SpotType) Optional~ParkingSpot~
    }
    class FirstAvailableSpotStrategy
    ParkingAllocationStrategy <|.. FirstAvailableSpotStrategy

    class FeeCalculationStrategy {
        <<interface>>
        +calculateFee(LocalDateTime, LocalDateTime, BigDecimal) BigDecimal
        +calculateBillableHours(LocalDateTime, LocalDateTime) long
    }
    class HourlyFeeStrategy
    FeeCalculationStrategy <|.. HourlyFeeStrategy

    class ParkingService {
        -ParkingLot parkingLot
        -ParkingAllocationStrategy allocationStrategy
        -FeeCalculationStrategy feeCalculationStrategy
        -Map~String,ParkingTicket~ activeTicketsById
        -Map~String,String~ activeTicketIdByRegistration
        -List~ParkingReceipt~ parkingHistory
        +parkVehicle(String, VehicleType, LocalDateTime) ParkingTicket
        +exitVehicle(String, LocalDateTime) ParkingReceipt
        +findActiveTicketByRegistration(String) ParkingTicket
    }
    ParkingService --> ParkingLot
    ParkingService --> ParkingAllocationStrategy : uses
    ParkingService --> FeeCalculationStrategy : uses
    ParkingService --> VehicleFactory : uses
    ParkingService "1" o-- "*" ParkingTicket
    ParkingService "1" o-- "*" ParkingReceipt

    class ReportService {
        -ParkingService parkingService
        +getAvailabilityByType() Map
        +getTotalRevenue() BigDecimal
        +getRevenueByVehicleType() Map
    }
    ReportService --> ParkingService

    class ConsoleUI {
        -Scanner scanner
        -ParkingService parkingService
        -ReportService reportService
        +run()
    }
    ConsoleUI --> ParkingService
    ConsoleUI --> ReportService
```

## Custom exceptions

| Exception                      | Purpose                           |
|---------------------------------|------------------------------------|
| `ParkingFullException`          | No compatible spot available      |
| `VehicleAlreadyParkedException` | Duplicate entry                   |
| `InvalidTicketException`        | Missing or already-closed ticket  |
| `VehicleNotFoundException`      | Requested vehicle not parked      |

## Enums

| Enum            | Values                 |
|------------------|-------------------------|
| `VehicleType`    | `BIKE`, `CAR`, `TRUCK`  |
| `SpotType`       | `BIKE`, `CAR`, `TRUCK`  |
| `TicketStatus`   | `ACTIVE`, `CLOSED`      |
