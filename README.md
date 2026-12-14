# Smart Parking Lot Management System

A console-based Java application for managing a multi-floor parking lot. It uses in-memory collections and requires no external dependencies.

## Features

- Automatic allocation of the first available compatible spot
- Vehicle entry, ticket generation and checkout
- Hourly billing, with partial hours rounded up and a minimum charge of one hour
- Vehicle search, parking availability, transaction history and revenue reports
- Input validation and custom exceptions

## Configuration

The parking lot has three floors, each with five bike spots, five car spots and two truck spots (36 spots in total).

| Vehicle | Hourly rate |
| --- | ---: |
| Bike | Rs. 20 |
| Car | Rs. 40 |
| Truck | Rs. 80 |

## Run locally

Requires JDK 17 or later. Run these commands from the project root.

Linux/macOS:

```bash
javac -d out $(find src -name "*.java")
java -cp out com.parkinglot.Main
```

Windows PowerShell:

```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java -Path src).FullName
java -cp out com.parkinglot.Main
```

## Tests

Linux/macOS:

```bash
javac -d out $(find src tests -name "*.java")
java -cp out com.parkinglot.ParkingSystemTest
```

Windows PowerShell:

```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java -Path src,tests).FullName
java -cp out com.parkinglot.ParkingSystemTest
```

The test runner checks vehicle entry and exit, allocation, billing, validation and reports.

## Project structure

- `src/com/parkinglot/` — application source code
- `tests/` — standalone Java tests
- `docs/` — [architecture](docs/architecture.md) and [class diagram](docs/class-diagram.md)

The application uses OOP, Java Collections, strategy interfaces, custom exceptions, `java.time` and `BigDecimal`.

## Limitations

Data is lost when the application closes. The application is single-threaded, uses fixed hourly rates and does not process payments. Screenshots are not included.

## License

MIT — see [LICENSE](LICENSE).
