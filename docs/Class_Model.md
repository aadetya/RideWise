# Class Model

## Package Overview

The root package is `com.airtribe.ridewise`.

| Package | Purpose |
|---|---|
| `model` | Core domain objects such as `Rider`, `Driver`, `Ride`, `FareReceipt`, `Location`, and enums. |
| `strategy` | Matching and fare algorithms behind small interfaces. |
| `service` | Application workflows and in-memory storage. |
| `exception` | Domain-specific runtime exceptions for clean console flow. |
| `util` | Shared utility code, currently ID generation. |
| `test` | JUnit tests organized with the same package names as production code. |

## Model Classes

| Class | Responsibility | Key Fields | Key Methods |
|---|---|---|---|
| `Location` | Immutable coordinate value object. | `x`, `y` | `distanceTo` |
| `Rider` | Stores rider identity and current location. | `id`, `name`, `location` | `distanceTo`, getters |
| `Driver` | Stores driver identity, vehicle, availability, and ride counters. | `id`, `name`, `currentLocation`, `available`, `vehicleType`, `assignedRideCount`, `completedRideCount` | `assignRide`, `completeRide`, `cancelAssignedRide`, `updateAvailability` |
| `Ride` | Owns the ride lifecycle and receipt reference. | `id`, `rider`, `driver`, `distance`, `status`, `fareReceipt` | `assignDriver`, `complete`, `cancel`, `getDriverId`, `getVehicleType`, `hasFareReceipt` |
| `FareReceipt` | Immutable fare record created at completion. | `rideId`, `amount`, `generatedAt` | getters, `toString` |
| `RideStatus` | Ride state enum. | `REQUESTED`, `ASSIGNED`, `COMPLETED`, `CANCELLED` | enum values |
| `VehicleType` | Vehicle category used in fare pricing. | `BIKE`, `AUTO`, `CAR` | enum values |

## Location

`Location` exists because distance is a domain concept in this assignment. `distanceTo` gives every strategy one shared place for coordinate math and keeps x/y validation close to the values.

## Service Classes

| Class or Interface | Responsibility |
|---|---|
| `RiderService` | Registers riders and looks them up by id. |
| `DriverService` | Registers drivers, lists availability, and changes driver assignment state. |
| `RideService` | Coordinates ride request, assignment, cancellation, completion, fare receipt creation, and ride history. |
| `RiderQueryService` | Gives `RideService` the rider lookup method it needs. |
| `AvailableDriverProvider` | Gives `RideService` driver availability lookup only. |
| `DriverAssignmentManager` | Gives `RideService` controlled driver state changes. |

## Service-Facing Interfaces

`RideService` needs rider lookup, available driver lookup, and controlled driver state changes. `RiderQueryService`, `AvailableDriverProvider`, and `DriverAssignmentManager` keep those dependencies narrow.

## Ride Lifecycle

| State | How It Starts | Allowed Next States |
|---|---|---|
| `REQUESTED` | `new Ride(...)` | `ASSIGNED`, `CANCELLED` |
| `ASSIGNED` | `Ride.assignDriver` | `COMPLETED`, `CANCELLED` |
| `COMPLETED` | `Ride.complete` | Terminal state |
| `CANCELLED` | `Ride.cancel` | Terminal state |

`Ride` owns these transitions. `RideService` decides when transitions happen, and the model enforces which transitions are legal.

## Strategy Extension Points

| Interface | Current Implementations | Extension Point |
|---|---|---|
| `RideMatchingStrategy` | `NearestDriverStrategy`, `LeastActiveDriverStrategy` | Add another class that implements `findDriver`, then wire it in `Main`. |
| `FareStrategy` | `DefaultFareStrategy`, `PeakHourFareStrategy` | Add another class that implements `calculateFare`, then wire it in `Main`. |

`Main` is the application wiring layer. It asks the user to select a matching strategy and a fare strategy before constructing `RideService`.

## Build and Test Files

| File or Folder | Purpose |
|---|---|
| `pom.xml` | Maven build, JUnit dependency, Surefire test runner, JaCoCo report setup. |
| `test/com/airtribe/ridewise` | Automated tests for console flow, models, strategies, services, and utilities. |
| `docs/Testing.md` | Test command reference and coverage summary. |
