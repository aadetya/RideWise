# Demo Scenarios

## Compile and Run

Maven is available for tests and repeatable builds:

```bash
mvn test
mvn verify
mvn compile
java -cp target/classes com.airtribe.ridewise.Main
```

`mvn verify` creates the JaCoCo report at `target/site/jacoco/index.html`.

The project can still be compiled and run with plain Java:

```bash
javac -d out $(find src -name "*.java")
java -cp out com.airtribe.ridewise.Main
```

Windows PowerShell alternative:

```powershell
$files = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
java -cp out com.airtribe.ridewise.Main
```

The app starts by asking for a ride matching strategy and a fare strategy. After that it shows the main menu.

## Automated Tests

The JUnit suite covers model validation, state transitions, strategy tie-breaking, service workflows, ID generation, and one full console path. Details are in `docs/Testing.md`.

## Scenario 1: NearestDriverStrategy

Startup choices:

```text
Ride matching strategy: 1
Fare strategy: 1
```

Steps:

| Action | Input |
|---|---|
| Add Rider | name `Aadi`, location `0, 0` |
| Add Driver | name `Driver A`, location `1, 1`, vehicle `CAR` |
| Add Driver | name `Driver B`, location `10, 10`, vehicle `BIKE` |
| Request Ride | rider id `RIDER-1`, distance `5` |

Expected result: `DRIVER-1` is assigned because `(1, 1)` is closer to the rider than `(10, 10)`.

## Scenario 2: Complete Ride

Continue from Scenario 1.

Steps:

| Action | Input |
|---|---|
| Complete Ride | ride id `RIDE-1` |
| View Available Drivers | menu option `3` |
| View Rides | menu option `6` |

Expected result: a `FareReceipt` is printed. With a `CAR` and distance `5`, default fare is `40 + 5 * 18 = 130.00`. The ride status becomes `COMPLETED`, and `DRIVER-1` appears as available again.

## Scenario 3: No Driver Available

Startup choices can use any matching and fare strategy.

Steps:

| Action | Input |
|---|---|
| Add Rider | name `No Driver Rider`, location `0, 0` |
| Request Ride | rider id `RIDER-1`, distance `3` |
| View Rides | menu option `6` |

Expected result: the console prints a clean no-driver message. The ride remains in history with status `CANCELLED` and no fare receipt.

## Scenario 4: LeastActiveDriverStrategy

Startup choices:

```text
Ride matching strategy: 2
Fare strategy: 1
```

Steps:

| Action | Input |
|---|---|
| Add Rider | name `Rider One`, location `0, 0` |
| Add Rider | name `Rider Two`, location `0, 0` |
| Add Driver | name `Driver A`, location `1, 1`, vehicle `CAR` |
| Add Driver | name `Driver B`, location `2, 2`, vehicle `CAR` |
| Request Ride | rider `RIDER-1`, distance `4` |
| Request Ride | rider `RIDER-2`, distance `4` |

Expected result: the first ride chooses `DRIVER-1` by tie-breaking. The second ride chooses `DRIVER-2` because `DRIVER-1` already has one assigned ride and is unavailable. In a larger run where multiple available drivers have different counts, the strategy chooses the lowest `assignedRideCount`, then lowest `completedRideCount`, then nearest distance, then smallest driver id.

## Scenario 5: PeakHourFareStrategy

Startup choices:

```text
Ride matching strategy: 1
Fare strategy: 2
```

Steps:

| Action | Input |
|---|---|
| Add Rider | name `Peak Rider`, location `0, 0` |
| Add Driver | name `Peak Driver`, location `1, 1`, vehicle `AUTO` |
| Request Ride | rider `RIDER-1`, distance `5` |
| Complete Ride | ride `RIDE-1` |

Expected result: default `AUTO` fare would be `25 + 5 * 12 = 85.00`. Peak fare applies a `1.5` multiplier, so the receipt amount is `127.50`.

## Invalid Input Checks

Console validation covers these flows:

| Mistake | Expected Behavior |
|---|---|
| Text entered for a numeric menu item | The app asks for a whole number again. |
| Text entered for distance or coordinates | The app asks for a valid number again. |
| Unknown vehicle type | The app asks for `BIKE`, `AUTO`, or `CAR`. |
| Unknown rider id | The app prints a clean service validation message. |
| Completing a cancelled ride | The app prints that only assigned rides can be completed. |
| Completing the same ride twice | The app prints that only assigned rides can be completed. |

## Design Coverage

The demo covers these design points:

| Concept | Where It Shows |
|---|---|
| Strategy Pattern | Startup selection changes matching and fare behavior. |
| DIP | `RideService` receives interfaces through its constructor. |
| ISP | `RideService` uses small service-facing interfaces. |
| DRY | Peak fare wraps default fare, so the pricing table stays in one place. |
| Law of Demeter | Console code prints ride details through `Ride` helper methods. |
| State consistency | Driver availability changes on assignment, completion, and cancellation. |

## Cleanup

Generated build folders are ignored by Git:

```text
out/
target/
```
