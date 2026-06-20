package com.airtribe.ridewise;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.service.DriverService;
import com.airtribe.ridewise.service.RideService;
import com.airtribe.ridewise.service.RiderService;
import com.airtribe.ridewise.strategy.DefaultFareStrategy;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.LeastActiveDriverStrategy;
import com.airtribe.ridewise.strategy.NearestDriverStrategy;
import com.airtribe.ridewise.strategy.PeakHourFareStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;
import com.airtribe.ridewise.util.IdGenerator;
import java.util.List;
import java.util.Scanner;

public final class Main {
    private static final Scanner SCANNER = new Scanner(System.in);

    private Main() {
    }

    public static void main(String[] args) {
        IdGenerator idGenerator = new IdGenerator();
        RiderService riderService = new RiderService(idGenerator);
        DriverService driverService = new DriverService(idGenerator);

        System.out.println("RideWise Console");
        RideMatchingStrategy matchingStrategy = selectMatchingStrategy();
        FareStrategy fareStrategy = selectFareStrategy();

        RideService rideService = new RideService(
                idGenerator,
                riderService,
                driverService,
                driverService,
                matchingStrategy,
                fareStrategy);

        runMenu(riderService, driverService, rideService);
    }

    private static RideMatchingStrategy selectMatchingStrategy() {
        while (true) {
            System.out.println();
            System.out.println("Choose ride matching strategy:");
            System.out.println("1. Nearest Driver");
            System.out.println("2. Least Active Driver");
            int choice = readMenuChoice("Enter choice: ");
            if (choice == 1) {
                return new NearestDriverStrategy();
            }
            if (choice == 2) {
                return new LeastActiveDriverStrategy();
            }
            System.out.println("Please choose 1 or 2.");
        }
    }

    private static FareStrategy selectFareStrategy() {
        while (true) {
            System.out.println();
            System.out.println("Choose fare strategy:");
            System.out.println("1. Default Fare");
            System.out.println("2. Peak Hour Fare");
            int choice = readMenuChoice("Enter choice: ");
            if (choice == 1) {
                return new DefaultFareStrategy();
            }
            if (choice == 2) {
                return new PeakHourFareStrategy(new DefaultFareStrategy());
            }
            System.out.println("Please choose 1 or 2.");
        }
    }

    private static void runMenu(RiderService riderService, DriverService driverService, RideService rideService) {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readMenuChoice("Enter choice: ");
            try {
                switch (choice) {
                    case 1:
                        addRider(riderService);
                        break;
                    case 2:
                        addDriver(driverService);
                        break;
                    case 3:
                        printDrivers(driverService.listAvailableDrivers());
                        break;
                    case 4:
                        requestRide(rideService);
                        break;
                    case 5:
                        completeRide(rideService);
                        break;
                    case 6:
                        printRides(rideService.listRides());
                        break;
                    case 7:
                        running = false;
                        System.out.println("Exiting RideWise.");
                        break;
                    default:
                        System.out.println("Please choose a menu option from 1 to 7.");
                }
            } catch (NoDriverAvailableException exception) {
                System.out.println(exception.getMessage());
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Could not complete that action: " + exception.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Add Rider");
        System.out.println("2. Add Driver");
        System.out.println("3. View Available Drivers");
        System.out.println("4. Request Ride");
        System.out.println("5. Complete Ride");
        System.out.println("6. View Rides");
        System.out.println("7. Exit");
    }

    private static void addRider(RiderService riderService) {
        String name = readNonBlankString("Rider name: ");
        Location location = readLocation("Rider location");
        Rider rider = riderService.registerRider(name, location);
        System.out.println("Rider added with id " + rider.getId() + ".");
    }

    private static void addDriver(DriverService driverService) {
        String name = readNonBlankString("Driver name: ");
        Location location = readLocation("Driver location");
        VehicleType vehicleType = readVehicleType();
        Driver driver = driverService.registerDriver(name, location, vehicleType);
        System.out.println("Driver added with id " + driver.getId() + ".");
    }

    private static void requestRide(RideService rideService) {
        String riderId = readNonBlankString("Rider id: ");
        double distance = readDouble("Trip distance in km: ");
        Ride ride = rideService.requestRide(riderId, distance);
        System.out.println("Ride requested successfully.");
        System.out.println("Ride id: " + ride.getId());
        System.out.println("Assigned driver: " + ride.getDriverId() + " / " + ride.getDriverName());
        System.out.println("Status: " + ride.getStatus());
        System.out.printf("Distance: %.2f km%n", ride.getDistance());
    }

    private static void completeRide(RideService rideService) {
        String rideId = readNonBlankString("Ride id: ");
        FareReceipt receipt = rideService.completeRide(rideId);
        System.out.println("Ride completed.");
        System.out.println(receipt);
    }

    private static String readNonBlankString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine();
            if (input != null && !input.trim().isEmpty()) {
                return input.trim();
            }
            System.out.println("Please enter a non-empty value.");
        }
    }

    private static int readMenuChoice(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine();
            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine();
            try {
                double value = Double.parseDouble(input.trim());
                if (Double.isFinite(value)) {
                    return value;
                }
                System.out.println("Please enter a finite number.");
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static Location readLocation(String label) {
        System.out.println(label + ":");
        double x = readDouble("  x: ");
        double y = readDouble("  y: ");
        return new Location(x, y);
    }

    private static VehicleType readVehicleType() {
        while (true) {
            System.out.print("Vehicle type (BIKE, AUTO, CAR): ");
            String input = SCANNER.nextLine();
            try {
                return VehicleType.valueOf(input.trim().toUpperCase());
            } catch (IllegalArgumentException exception) {
                System.out.println("Please enter BIKE, AUTO, or CAR.");
            }
        }
    }

    private static void printDrivers(List<Driver> drivers) {
        if (drivers.isEmpty()) {
            System.out.println("No drivers are available right now.");
            return;
        }
        System.out.println("Available drivers:");
        for (Driver driver : drivers) {
            System.out.printf(
                    "%s | %s | %s | location %s | assigned %d | completed %d%n",
                    driver.getId(),
                    driver.getName(),
                    driver.getVehicleType(),
                    driver.getCurrentLocation(),
                    driver.getAssignedRideCount(),
                    driver.getCompletedRideCount());
        }
    }

    private static void printRides(List<Ride> rides) {
        if (rides.isEmpty()) {
            System.out.println("No rides have been requested yet.");
            return;
        }
        System.out.println("Rides:");
        for (Ride ride : rides) {
            String fareText = ride.hasFareReceipt()
                    ? String.format("%.2f", ride.getFareReceipt().getAmount())
                    : "N/A";
            System.out.printf(
                    "%s | rider %s/%s | driver %s/%s | distance %.2f km | status %s | fare %s%n",
                    ride.getId(),
                    ride.getRiderId(),
                    ride.getRiderName(),
                    ride.getDriverId(),
                    ride.getDriverName(),
                    ride.getDistance(),
                    ride.getStatus(),
                    fareText);
        }
    }
}
