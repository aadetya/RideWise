# RideWise

RideWise is a plain Java, console-based low-level design project for a simplified ride-sharing system. It models the core flow of registering riders and drivers, requesting a ride, assigning a driver, completing or cancelling rides, calculating fare, and keeping ride history in memory.

## Project Scope

RideWise supports:

| Feature | Description |
|---|---|
| Rider registration | Adds riders with generated ids and x/y locations. |
| Driver registration | Adds drivers with generated ids, current location, availability, and vehicle type. |
| Available driver listing | Shows drivers currently available for assignment. |
| Ride request | Creates a ride, stores it immediately, and assigns a driver through the selected matching strategy. |
| Driver matching strategies | Supports nearest-driver and least-active-driver selection. |
| Fare strategies | Supports default fare and peak-hour fare. |
| Ride lifecycle | Tracks `REQUESTED`, `ASSIGNED`, `COMPLETED`, and `CANCELLED` states. |
| Fare receipt | Generates a receipt when a ride is completed. |
| Ride history | Shows all rides, including cancelled no-driver requests. |
| Console validation | Handles invalid menu choices, numeric input, vehicle types, and missing ids cleanly. |

The system uses in-memory maps. There is no database, authentication, network layer, persistence, payment flow, maps API, or UI framework.

## Tech Stack

| Area | Tooling |
|---|---|
| Language | Java |
| Build | Maven |
| Tests | JUnit Jupiter |
| Test runner | Maven Surefire |
| Coverage | JaCoCo |
| Runtime app | Console application |

Production code uses only the Java standard library. Maven dependencies are used for testing and coverage reporting.

## Package Structure

```text
src/
└── com/
    └── airtribe/
        └── ridewise/
            ├── Main.java
            ├── model/
            ├── strategy/
            ├── service/
            ├── exception/
            └── util/

test/
└── com/
    └── airtribe/
        └── ridewise/
            ├── MainConsoleTest.java
            ├── model/
            ├── strategy/
            ├── service/
            └── util/

docs/
├── Requirements.md
├── Class_Model.md
├── SOLID_Principles.md
├── Object_Relationships.md
├── Demo_Scenarios.md
└── Testing.md
```

## Main Classes

| Class or Interface | Responsibility |
|---|---|
| `Main` | Console input/output and dependency wiring. |
| `Rider` | Rider identity and current location. |
| `Driver` | Driver identity, location, vehicle type, availability, and ride counters. |
| `Ride` | Ride lifecycle, assigned driver reference, distance, status, and fare receipt. |
| `FareReceipt` | Immutable receipt created when a ride completes. |
| `Location` | Immutable coordinate value object with distance calculation. |
| `RiderService` | Rider registration and lookup. |
| `DriverService` | Driver registration, availability, and driver state changes. |
| `RideService` | Ride request, assignment, cancellation, completion, and ride history. |
| `RideMatchingStrategy` | Driver selection contract. |
| `FareStrategy` | Fare calculation contract. |
| `IdGenerator` | Readable id generation such as `RIDER-1`, `DRIVER-1`, and `RIDE-1`. |

## Design Overview

`Main` is the application wiring layer. It asks the user to choose a ride matching strategy and a fare strategy before creating `RideService`.

`RideService` depends on interfaces:

| Dependency | Purpose |
|---|---|
| `RiderQueryService` | Looks up riders by id. |
| `AvailableDriverProvider` | Provides available drivers for matching. |
| `DriverAssignmentManager` | Updates driver assignment, completion, and cancellation state. |
| `RideMatchingStrategy` | Selects a driver for a rider. |
| `FareStrategy` | Calculates fare for an assigned ride. |

This keeps ride workflow code independent from registration APIs and concrete algorithms.

## Ride Matching

RideWise has two matching strategies:

| Strategy | Selection Rules |
|---|---|
| `NearestDriverStrategy` | Chooses the nearest available driver. Ties are resolved by lower assigned ride count and then smaller driver id. |
| `LeastActiveDriverStrategy` | Chooses the available driver with the lowest assigned ride count. Ties are resolved by completed count, distance, and then smaller driver id. |

Strategies only select drivers. They do not change driver availability or ride counts. Driver state changes are handled by `DriverService`.

## Fare Calculation

Vehicle type affects fare:

| Vehicle Type | Base Fare | Per Km Rate |
|---|---:|---:|
| `BIKE` | 15 | 8 |
| `AUTO` | 25 | 12 |
| `CAR` | 40 | 18 |

Default fare:

```text
fare = baseFare + distance * perKmRate
```

Peak-hour fare wraps another fare strategy and applies a multiplier. The default multiplier is `1.5`.

## Ride Lifecycle

```text
REQUESTED -> ASSIGNED -> COMPLETED
REQUESTED -> CANCELLED
ASSIGNED  -> CANCELLED
```

Lifecycle rules are enforced by `Ride`:

| State | Meaning |
|---|---|
| `REQUESTED` | Ride was created and is waiting for assignment. |
| `ASSIGNED` | A driver has been assigned and made unavailable. |
| `COMPLETED` | Fare has been calculated, receipt has been attached, and driver is available again. |
| `CANCELLED` | Ride has been cancelled. A no-driver request is also stored as cancelled. |

Invalid transitions throw `IllegalStateException`. For example, completing a cancelled ride or cancelling a completed ride fails cleanly.

## Build and Run

Compile with Maven:

```bash
mvn compile
```

Run the console app after Maven compilation:

```bash
java -cp target/classes com.airtribe.ridewise.Main
```

Plain Java fallback:

```bash
javac -d out $(find src -name "*.java")
java -cp out com.airtribe.ridewise.Main
```

Windows PowerShell fallback:

```powershell
$files = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
java -cp out com.airtribe.ridewise.Main
```

## Console Menu

The app starts with strategy selection:

```text
Choose ride matching strategy:
1. Nearest Driver
2. Least Active Driver

Choose fare strategy:
1. Default Fare
2. Peak Hour Fare
```

Main menu:

```text
1. Add Rider
2. Add Driver
3. View Available Drivers
4. Request Ride
5. Complete Ride
6. View Rides
7. Exit
```

## Tests and Coverage

Run the JUnit suite:

```bash
mvn test
```

Run tests and generate coverage:

```bash
mvn verify
```

Coverage report:

```text
target/site/jacoco/index.html
```

Latest local verification:

| Metric | Result |
|---|---:|
| Tests | 64 |
| Failures | 0 |
| Errors | 0 |
| Instruction coverage | 93.35% |
| Branch coverage | 84.09% |
| Line coverage | 94.24% |

Test coverage includes:

| Area | Tests |
|---|---|
| Models | Validation, lifecycle rules, fare receipt behavior, driver availability counters. |
| Strategies | Matching tie-breakers, fare formulas, peak multiplier, no-driver responses. |
| Services | Registration, lookup, assignment, completion, cancellation, no-driver cancellation history. |
| Console | One full menu flow with invalid input, no-driver handling, completion, and ride history. |
| Utility | Prefix-based id generation. |

More detail is available in [docs/Testing.md](docs/Testing.md).

## Documentation

| Document | Purpose |
|---|---|
| [docs/Requirements.md](docs/Requirements.md) | Functional and non-functional requirement mapping. |
| [docs/Class_Model.md](docs/Class_Model.md) | Package overview, class responsibilities, lifecycle, and extension points. |
| [docs/SOLID_Principles.md](docs/SOLID_Principles.md) | SOLID, DRY, KISS, YAGNI, and Law of Demeter explanation with implementation references. |
| [docs/Object_Relationships.md](docs/Object_Relationships.md) | Associations, composition, service dependencies, request flow, and completion flow. |
| [docs/Demo_Scenarios.md](docs/Demo_Scenarios.md) | Manual demo steps for strategies, fare calculation, no-driver cases, and completion. |
| [docs/Testing.md](docs/Testing.md) | Test commands, coverage summary, and test coverage map. |

## Quick Demo Path

Use this path to demonstrate the main behavior:

1. Select `Nearest Driver`.
2. Select `Default Fare`.
3. Add a rider at `0, 0`.
4. Add `Driver A` at `1, 1` with vehicle `CAR`.
5. Add `Driver B` at `10, 10` with vehicle `BIKE`.
6. Request a ride for `RIDER-1` with distance `5`.
7. Confirm that `DRIVER-1` is assigned.
8. Complete `RIDE-1`.
9. Confirm that the receipt amount is `130.00`.
10. View available drivers and confirm that `DRIVER-1` is available again.

Additional demo paths for least-active matching, peak fare, invalid input, and no-driver cancellation are listed in [docs/Demo_Scenarios.md](docs/Demo_Scenarios.md).

## Assumptions

| Assumption | Reason |
|---|---|
| Locations are simple x/y coordinates. | This keeps distance calculation local and avoids maps/geocoding dependencies. |
| All data is in memory. | The assignment is focused on LLD and console behavior. |
| One driver can have one active ride at a time. | Driver availability is represented as a boolean. |
| Fare is based on supplied trip distance. | Route calculation is outside the project scope. |
| Peak pricing is selected explicitly at startup. | No system clock or time-window rules are needed for this version. |

## Generated Files

These folders are generated locally and ignored by Git:

```text
out/
target/
```
