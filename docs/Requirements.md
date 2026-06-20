# RideWise Requirements

RideWise is an in-memory, console-based Java LLD assignment. The scope covers rider registration, driver registration, ride assignment, fare calculation, and ride history.

## Functional Requirements

| Requirement | Implemented In | Notes |
|---|---|---|
| Register riders | `RiderService.registerRider` | Creates a `Rider` with a generated `RIDER-*` id and stores it in an in-memory map. |
| Register drivers | `DriverService.registerDriver` | Creates an available `Driver` with a generated `DRIVER-*` id and a `VehicleType`. |
| Show available drivers | `DriverService.listAvailableDrivers`, `Main.printDrivers` | Filters available drivers inside the driver service and prints them from the console layer. |
| Request a ride | `RideService.requestRide` | Creates the ride, stores it immediately, asks the matching strategy for a driver, then assigns or cancels the ride. |
| Match ride to driver using a strategy | `RideMatchingStrategy`, `NearestDriverStrategy`, `LeastActiveDriverStrategy` | `RideService` calls the interface, and `Main` chooses the concrete algorithm. |
| Calculate fare using a strategy | `FareStrategy`, `DefaultFareStrategy`, `PeakHourFareStrategy` | Fare logic stays outside `RideService` and outside `Main`. |
| Track ride status | `RideStatus`, `Ride.assignDriver`, `Ride.complete`, `Ride.cancel` | The status values are `REQUESTED`, `ASSIGNED`, `COMPLETED`, and `CANCELLED`. |
| Complete a ride and create receipt | `RideService.completeRide`, `FareReceipt`, `Ride.complete` | Completion calculates fare, creates a receipt, attaches it to the ride, and releases the driver. |
| View all rides | `RideService.listRides`, `Main.printRides` | Completed, assigned, requested, and cancelled rides remain visible in history. |
| Handle invalid console input | `Main.readMenuChoice`, `Main.readDouble`, `Main.readVehicleType`, service validations | Normal input mistakes print clean messages and return to the menu. |
| No-driver flow | `RideService.requestRide`, `NoDriverAvailableException` | The ride is saved, marked `CANCELLED`, and the console prints a readable message. |
| Driver availability after completion | `RideService.completeRide`, `DriverService.markDriverCompleted`, `Driver.completeRide` | Completing a ride makes the driver available again and increments completed count. |
| Driver availability after cancellation | `RideService.cancelRide`, `DriverService.markDriverAvailableAfterCancellation`, `Driver.cancelAssignedRide` | Cancelling an assigned ride releases the driver and leaves completed ride count unchanged. |

## Console Menu

| Menu Item | Implemented In | Notes |
|---|---|---|
| Add Rider | `Main.addRider` | Reads name and location, then calls `RiderService`. |
| Add Driver | `Main.addDriver` | Reads name, location, and vehicle type, then calls `DriverService`. |
| View Available Drivers | `Main.printDrivers` | Calls `DriverService.listAvailableDrivers`. |
| Request Ride | `Main.requestRide` | Calls `RideService.requestRide` and handles `NoDriverAvailableException`. |
| Complete Ride | `Main.completeRide` | Calls `RideService.completeRide` and prints the `FareReceipt`. |
| View Rides | `Main.printRides` | Calls `RideService.listRides`. |
| Exit | `Main.runMenu` | Ends the loop cleanly. |

## Non-Functional Requirements

| Requirement | Implemented In | Notes |
|---|---|---|
| Plain Java | Whole project | There are no external libraries, frameworks, database, networking, or persistence layer. |
| Maven build | `pom.xml` | Maven is used for compilation, JUnit tests, and coverage reporting. |
| JUnit coverage | `test/com/airtribe/ridewise` | Tests cover models, strategies, services, ID generation, and one console flow. |
| Coverage report | JaCoCo in `pom.xml` | `mvn verify` generates `target/site/jacoco/index.html`. |
| In-memory storage | `RiderService`, `DriverService`, `RideService` | Each service owns a `LinkedHashMap` for predictable display order. |
| Encapsulation | `model` classes and services | Fields are private, and state changes go through controlled methods. |
| Deterministic matching | `NearestDriverStrategy`, `LeastActiveDriverStrategy` | Ties are resolved with explicit rules so demos are repeatable. |
| Defensive list returns | `listRiders`, `listDrivers`, `listAvailableDrivers`, `listRides` | Services return unmodifiable list copies. |
| Readable IDs | `IdGenerator.generateId` | IDs use prefixes such as `RIDER-1`, `DRIVER-1`, and `RIDE-1`. |
| Law of Demeter | `Ride.getDriverId`, `Ride.getVehicleType`, `Ride.getRiderName` | Services and console code use helper methods where that keeps access simple. |
| Plain Java fallback | `docs/Demo_Scenarios.md` | The project can also run with `javac -d out $(find src -name "*.java")`. |

## Test Coverage Map

| Requirement Area | Automated Tests |
|---|---|
| Model validation and lifecycle rules | `LocationTest`, `RiderTest`, `DriverTest`, `RideTest`, `FareReceiptTest` |
| Matching strategies | `RideMatchingStrategyTest` |
| Fare strategies | `FareStrategyTest` |
| Service workflows | `RiderServiceTest`, `DriverServiceTest`, `RideServiceTest` |
| Console validation and menu flow | `MainConsoleTest` |
| ID generation | `IdGeneratorTest` |
