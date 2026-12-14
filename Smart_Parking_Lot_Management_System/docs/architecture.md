# Architecture

`Main` creates the parking lot, allocation and pricing strategies, services and console interface.

| Package | Responsibility |
| --- | --- |
| `ui` | Console input and output |
| `service` | Parking operations and reports |
| `strategy` | Spot allocation and fee calculation |
| `model` | Vehicles, floors, spots, tickets and receipts |
| `config` | Parking layout and hourly rates |
| `enums` | Vehicle, spot and ticket types |
| `exception` | Parking-related exceptions |
| `util` | Input validation |

`ParkingService` stores active tickets and registration lookups in maps, and completed transactions in a list. Allocation and pricing are passed through strategy interfaces so they can be changed independently of the service. The console delegates parking operations to the services.
