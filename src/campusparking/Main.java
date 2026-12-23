package campusparking;

import campusparking.command.CommandInvoker;
import campusparking.controller.ParkingController;
import campusparking.facade.CampusParkingFacade;
import campusparking.model.*;
import campusparking.observer.*;
import campusparking.strategy.StudentPermitPolicy;
import campusparking.support.ParkingConfiguration;
import campusparking.support.SpaceFactory;
import campusparking.view.ParkingConsoleView;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // 1. Initialize campus configuration
        ParkingConfiguration config = ParkingConfiguration.getInstance();
        config.setCampusName("Main Campus");

        // 2. Initialize system components
        CampusParkingFacade facade =
                new CampusParkingFacade(new StudentPermitPolicy());

        ParkingConsoleView view = new ParkingConsoleView();

        OccupancyAuditLogObserver auditLog =
                new OccupancyAuditLogObserver();

        ParkingController controller = new ParkingController(
                facade,
                new CommandInvoker(),
                view,
                auditLog
        );

        // 3. Register observers
        facade.registerObserver(new DriverNotificationObserver());
        facade.registerObserver(auditLog);

        view.showBanner(config.getCampusName());

        // 4. Create parking spaces and zones
        view.showSection("Parking Setup");

        controller.addParkingSpace(
                SpaceFactory.createSpace("SP-STD-1", "A", SpaceCategory.STANDARD));

        controller.addParkingSpace(
                SpaceFactory.createSpace("SP-STD-2", "A", SpaceCategory.STANDARD));

        controller.addParkingSpace(
                SpaceFactory.createSpace("SP-PRI-1", "B", SpaceCategory.PRIORITY));

        controller.addParkingSpace(
                SpaceFactory.createSpace("SP-VIS-1", "C", SpaceCategory.VISITOR));

        controller.addParkingSpace(
                SpaceFactory.createSpace("SP-ACC-1", "A", SpaceCategory.ACCESSIBLE));

        // 5. Register sample drivers
        view.showSection("Driver Registration");

        controller.registerDriver(
                new Driver("DRV-STU-1", "Omar Hassan",
                        DriverCategory.STUDENT,
                        new Vehicle("ABC-123", "Sedan")));

        controller.registerDriver(
                new Driver("DRV-STF-1", "Dr. Nadia Karim",
                        DriverCategory.STAFF,
                        new Vehicle("STF-778", "SUV")));

        controller.registerDriver(
                new Driver("DRV-VIS-1", "Youssef Adel",
                        DriverCategory.VISITOR,
                        new Vehicle("VIS-404", "Hatchback")));

        controller.registerDriver(
                new Driver("DRV-ACC-1", "Salma Tarek",
                        DriverCategory.ACCESSIBLE,
                        new Vehicle("ACC-901", "Crossover")));

        // 6. Display initial system information
        controller.showAllSpaces();
        controller.showDrivers();

        // 7. Start interactive application
        view.showSection("Campus Parking Management System");

        Scanner scanner = new Scanner(System.in);

        controller.runInteractiveMenu(scanner);

        scanner.close();
    }
}