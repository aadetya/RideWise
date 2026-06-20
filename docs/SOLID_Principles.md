# SOLID Principles

RideWise applies SOLID through small classes, narrow interfaces, and constructor-injected strategies. The examples below point to concrete files and methods.

## SRP

Single Responsibility Principle means a class should have one primary reason to change.

Responsibility split:

| Class | Responsibility |
|---|---|
| `RiderService` | Rider registration and rider lookup. |
| `DriverService` | Driver registration, availability, and driver ride counters. |
| `RideService` | Ride request, assignment, cancellation, completion, and history. |
| `NearestDriverStrategy` | Selects the closest available driver with deterministic tie-breaking. |
| `LeastActiveDriverStrategy` | Selects the least assigned available driver with deterministic tie-breaking. |
| `DefaultFareStrategy` | Calculates the normal fare from vehicle type and distance. |
| `PeakHourFareStrategy` | Applies a multiplier through a wrapped `FareStrategy`. |
| `Main` | Console input, output, and dependency wiring. |
| `Location` | Coordinate validation and distance calculation. |
| `IdGenerator` | Readable ID generation. |

Driver matching, fare calculation, and input handling are separate concerns. Placing all three in `Main` would make the console class responsible for every business rule change.

## OCP

Open/Closed Principle means the ride workflow should accept new algorithms with minimal change to existing workflow code.

`RideService` calls:

```java
rideMatchingStrategy.findDriver(rider, availableDrivers);
fareStrategy.calculateFare(ride);
```

`RideService` has no branch for nearest, least-active, default fare, or peak fare. A new matching strategy only needs a new `RideMatchingStrategy` implementation and one wiring change in `Main`. A new fare strategy follows the same pattern with `FareStrategy`.

Adding a new vehicle type would touch `VehicleType`, `DefaultFareStrategy`, and the vehicle input text in `Main.readVehicleType`. The request, assignment, cancellation, and completion flow would remain the same.

`RideService` has no selected-strategy checks with `if` or `switch`. Branching by algorithm name would make the workflow class grow every time a new algorithm is added.

## LSP

Liskov Substitution Principle means each implementation should respect the contract of its interface.

`NearestDriverStrategy` and `LeastActiveDriverStrategy` follow the same `RideMatchingStrategy` contract: they accept a non-null rider, accept an empty driver list, leave the list untouched, and return either an available driver or `null`. `RideService` handles `null` consistently by cancelling the stored ride and throwing `NoDriverAvailableException`.

`DefaultFareStrategy` and `PeakHourFareStrategy` follow the same `FareStrategy` contract: they calculate a non-negative fare from a valid ride and leave ride state untouched. `PeakHourFareStrategy` wraps another fare strategy, which keeps its input expectations aligned with the base strategy.

Matching strategies use the same no-driver response. Mixing exceptions in one strategy with `null` in another would force `RideService` to handle each implementation differently.

## ISP

Interface Segregation Principle means a class should receive only the methods required for its work.

`RideMatchingStrategy` has one method: `findDriver`. `FareStrategy` has one method: `calculateFare`.

For service dependencies, `RideService` depends on:

| Interface | Method Used By `RideService` |
|---|---|
| `RiderQueryService` | `getRiderById` |
| `AvailableDriverProvider` | `listAvailableDrivers` |
| `DriverAssignmentManager` | `markDriverAssigned`, `markDriverCompleted`, `markDriverAvailableAfterCancellation` |

`RideService` has no access to `registerRider`, `registerDriver`, or service maps. `Main` uses concrete services because it wires the application together.

Injecting the full `RiderService` and `DriverService` APIs into `RideService` would expose registration methods to the ride workflow. Narrow interfaces keep that boundary clear.

## DIP

Dependency Inversion Principle means high-level workflow code should depend on abstractions for the behavior that can vary.

`RideService` receives these dependencies through its constructor:

| Dependency | Type |
|---|---|
| Rider lookup | `RiderQueryService` |
| Available driver lookup | `AvailableDriverProvider` |
| Driver assignment updates | `DriverAssignmentManager` |
| Matching algorithm | `RideMatchingStrategy` |
| Fare algorithm | `FareStrategy` |

`Main` creates `NearestDriverStrategy`, `LeastActiveDriverStrategy`, `DefaultFareStrategy`, or `PeakHourFareStrategy` based on user input and injects the selected objects. `RideService` receives strategy interfaces through its constructor.

Creating `new NearestDriverStrategy()` inside `RideService` would lock the workflow to one algorithm. Constructor injection keeps algorithm choice outside the workflow.

## DRY, KISS, YAGNI, and Law of Demeter

Distance math lives in `Location.distanceTo`, fare math lives in `FareStrategy` implementations, driver availability changes go through `DriverService`, and ride transitions are handled by `Ride`. `PeakHourFareStrategy` reuses another fare strategy, which keeps the pricing table in one place.

The system uses in-memory maps, simple x/y coordinates, and deterministic console flows. Payments, wallets, OTP, ratings, persistence, notifications, and route optimization are outside the scope of this LLD assignment.

For Law of Demeter, `RideService` uses helpers such as `Ride.getDriverId` and `Ride.getVehicleType`. `Main` calls services and formatting helpers; it never reaches into maps or changes driver or ride internals directly.

## Test Support

The JUnit tests reinforce the design boundaries:

| Principle | Test Coverage |
|---|---|
| SRP | Model tests check model rules, service tests check workflows, strategy tests check algorithms. |
| OCP | `RideServiceTest` injects custom matching and fare strategies without changing `RideService`. |
| LSP | Strategy tests assert shared behavior for no-driver cases, null validation, and no list mutation. |
| ISP | `RideServiceTest.constructorRequiresAllDependencies` verifies the constructor-level dependency boundary. |
| DIP | Custom strategy and fixed-fare tests show that `RideService` works through interfaces. |
