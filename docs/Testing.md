# Testing

RideWise uses JUnit Jupiter through Maven for automated tests. The application code has no runtime framework dependency; JUnit and JaCoCo are test/build dependencies only.

## Commands

Run the full test suite:

```bash
mvn test
```

Run tests and generate the JaCoCo coverage report:

```bash
mvn verify
```

Open the generated HTML report:

```bash
open target/site/jacoco/index.html
```

The same report is also available as CSV and XML:

```text
target/site/jacoco/jacoco.csv
target/site/jacoco/jacoco.xml
```

## Current Coverage

Latest local run:

| Metric | Result |
|---|---:|
| JUnit tests | 64 |
| Failures | 0 |
| Errors | 0 |
| Instruction coverage | 93.35% |
| Branch coverage | 84.09% |
| Line coverage | 94.24% |

## Test Structure

| Test Class | Coverage Area |
|---|---|
| `MainConsoleTest` | Menu flow, invalid input loops, no-driver handling, completion, ride history output. |
| `LocationTest` | Coordinate validation, Euclidean distance, readable formatting. |
| `RiderTest` | Rider validation, trimming, location distance helper. |
| `DriverTest` | Availability, assignment count, completion count, cancellation behavior, invalid transitions. |
| `RideTest` | Ride lifecycle transitions, receipt attachment, illegal state transitions, helper methods. |
| `FareReceiptTest` | Receipt validation, immutability, display formatting. |
| `RideMatchingStrategyTest` | Nearest-driver selection, least-active selection, deterministic tie-breaking, no mutation of input lists. |
| `FareStrategyTest` | Vehicle pricing table, peak multiplier, rounding, constructor validation. |
| `RiderServiceTest` | Rider registration, lookup, list immutability, bad id handling. |
| `DriverServiceTest` | Driver registration, availability filtering, assignment/completion/cancellation state changes. |
| `RideServiceTest` | Request flow, injected strategy use, injected fare use, no-driver cancellation, completion, cancellation, dependency validation. |
| `IdGeneratorTest` | Prefix-specific counters and invalid prefix handling. |

## What the Tests Prove

| Behavior | Test Evidence |
|---|---|
| A ride with no driver is still stored as `CANCELLED`. | `RideServiceTest.noDriverAvailableCancelsStoredRideAndThrowsCleanException` |
| Completing a ride generates a receipt and releases the driver. | `RideServiceTest.completeRideUsesInjectedFareStrategyAndRestoresDriverAvailability` |
| Completing cancelled or completed rides fails cleanly. | `RideServiceTest.completeRideRejectsCancelledCompletedAndUnknownRides` |
| Cancelling an assigned ride releases the driver without incrementing completed count. | `RideServiceTest.cancelAssignedRideRestoresDriverAvailability` |
| Matching strategies are deterministic. | `RideMatchingStrategyTest` tie-breaker tests |
| `RideService` uses injected abstractions. | `RideServiceTest.requestRideUsesInjectedMatchingStrategy` and fixed-fare test |
| Console input mistakes do not crash the app. | `MainConsoleTest.consoleFlowHandlesInvalidInputNoDriverCompletionAndRideHistory` |

## Manual Checks Kept in the Docs

The JUnit suite covers business behavior and one complete console path. `Demo_Scenarios.md` still lists manual flows because the assignment is console-based, and those steps are useful during grading or a live walkthrough.
