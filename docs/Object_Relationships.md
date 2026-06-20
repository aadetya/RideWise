# Object Relationships

## Text Diagram

```text
Rider 1 ---- * Ride
Driver 1 ---- * Ride
Ride 1 ---- 0..1 FareReceipt
RideService ---- RideMatchingStrategy
RideService ---- FareStrategy
RideService ---- RiderQueryService
RideService ---- AvailableDriverProvider
RideService ---- DriverAssignmentManager
DriverService ---- Driver
RiderService ---- Rider
```

## Rider to Ride

A `Rider` can have many rides over time. Each `Ride` stores one `Rider` reference. `RiderService` owns rider registration, and `RideService` receives riders through `RiderQueryService.getRiderById`.

## Driver to Ride

A `Driver` can be assigned to many rides over the life of the app, one active ride at a time in this simplified model. `Ride.assignDriver` stores the driver reference, while `DriverService.markDriverAssigned` changes availability and increments the assignment count.

Driver counters are intentionally separate:

| Counter | Updated By | Meaning |
|---|---|---|
| `assignedRideCount` | `Driver.assignRide` | Number of rides assigned to the driver. Cancelled assigned rides still count as assigned work. |
| `completedRideCount` | `Driver.completeRide` | Number of assigned rides completed successfully. |

## Ride to FareReceipt Composition

`Ride` owns `FareReceipt`. A receipt is created only when a ride completes, and it is stored inside the ride with `Ride.complete`. A separate receipt collection is unnecessary because a receipt belongs to one completed ride in this app.

The relationship is optional until completion:

```text
REQUESTED or ASSIGNED or CANCELLED ride -> no FareReceipt
COMPLETED ride -> one FareReceipt
```

## RideService to Strategies

`RideService` has references to `RideMatchingStrategy` and `FareStrategy`. This is composition: the service receives behavior objects and delegates matching and pricing to them.

Composition fits here because matching and fare calculation vary independently from ride lifecycle. An inheritance-based service hierarchy such as `NearestDefaultRideService` or `PeakLeastActiveRideService` would grow quickly as combinations increase.

## RideService to Service Interfaces

`RideService` depends on small interfaces:

| Interface | Why It Exists |
|---|---|
| `RiderQueryService` | Ride request needs rider lookup. |
| `AvailableDriverProvider` | Ride request needs available drivers. |
| `DriverAssignmentManager` | Ride lifecycle needs controlled driver state changes. |

This keeps `RideService` focused on ride workflows. `DriverService` owns driver state, and `RiderService` owns rider records.

## Request Flow

```text
Main
  -> RideService.requestRide
      -> RiderQueryService.getRiderById
      -> AvailableDriverProvider.listAvailableDrivers
      -> RideMatchingStrategy.findDriver
      -> Ride.assignDriver or Ride.cancel
      -> DriverAssignmentManager.markDriverAssigned
```

If no driver is returned by the strategy, the ride remains in history with status `CANCELLED`.

## Completion Flow

```text
Main
  -> RideService.completeRide
      -> FareStrategy.calculateFare
      -> new FareReceipt
      -> Ride.complete
      -> DriverAssignmentManager.markDriverCompleted
```

The receipt is attached to the ride during completion. Driver release is delegated to `DriverService`.
