package campusparking;

import campusparking.command.CommandInvoker;
import campusparking.controller.ParkingController;
import campusparking.facade.CampusParkingFacade;
import campusparking.model.Driver;
import campusparking.model.DriverCategory;
import campusparking.model.Reservation;
import campusparking.model.SpaceCategory;
import campusparking.model.Vehicle;
import campusparking.observer.DriverNotificationObserver;
import campusparking.observer.OccupancyAuditLogObserver;
import campusparking.strategy.AccessiblePermitPolicy;
import campusparking.strategy.StaffPriorityPolicy;
import campusparking.strategy.StudentPermitPolicy;
import campusparking.strategy.VisitorHourlyPolicy;
import campusparking.support.ParkingConfiguration;
import campusparking.support.SpaceFactory;
import campusparking.view.ParkingConsoleView;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ParkingConfiguration config = ParkingConfiguration.getInstance();
        config.setCampusName("Engineering & Main Campus");
        config.setVisitorParkingEnabled(true);

        CampusParkingFacade facade = new CampusParkingFacade(new StudentPermitPolicy());
        CommandInvoker commandInvoker = new CommandInvoker();
        ParkingConsoleView view = new ParkingConsoleView();
        DriverNotificationObserver driverObserver = new DriverNotificationObserver();
        OccupancyAuditLogObserver auditObserver = new OccupancyAuditLogObserver();

        ParkingController controller = new ParkingController(facade, commandInvoker, view, auditObserver);

        runScenarioDemo(config, facade, driverObserver, auditObserver, controller, view);

        try (Scanner scanner = new Scanner(System.in)) {
            controller.runInteractiveMenu(scanner);
        }
    }

    private static void runScenarioDemo(ParkingConfiguration config,
                                        CampusParkingFacade facade,
                                        DriverNotificationObserver driverObserver,
                                        OccupancyAuditLogObserver auditObserver,
                                        ParkingController controller,
                                        ParkingConsoleView view) {
        view.showBanner(config.getCampusName());

        // Step 1: Initialize sample spaces (via SpaceFactory) and drivers
        view.showSection("STEP 1: Initialize Parking Spaces (SpaceFactory) & Drivers");
        controller.addParkingSpace(SpaceFactory.createSpace("SP-STD-1", "A", SpaceCategory.STANDARD));
        controller.addParkingSpace(SpaceFactory.createSpace("SP-STD-2", "A", SpaceCategory.STANDARD));
        controller.addParkingSpace(SpaceFactory.createSpace("SP-PRI-1", "B", SpaceCategory.PRIORITY));
        controller.addParkingSpace(SpaceFactory.createSpace("SP-VIS-1", "C", SpaceCategory.VISITOR));
        controller.addParkingSpace(SpaceFactory.createSpace("SP-ACC-1", "A", SpaceCategory.ACCESSIBLE));

        controller.registerDriver(new Driver("DRV-STU-1", "Omar Hassan", DriverCategory.STUDENT,
                new Vehicle("ABC-123", "Sedan")));
        controller.registerDriver(new Driver("DRV-STF-1", "Dr. Nadia Karim", DriverCategory.STAFF,
                new Vehicle("STF-778", "SUV")));
        controller.registerDriver(new Driver("DRV-VIS-1", "Youssef Adel", DriverCategory.VISITOR,
                new Vehicle("VIS-404", "Hatchback")));
        controller.registerDriver(new Driver("DRV-ACC-1", "Salma Tarek", DriverCategory.ACCESSIBLE,
                new Vehicle("ACC-901", "Crossover")));

        controller.showAllSpaces();
        controller.showDrivers();

        // Step 2: Register Observers with CampusParkingFacade
        view.showSection("STEP 2: Register Observers with CampusParkingFacade");
        facade.registerObserver(driverObserver);
        facade.registerObserver(auditObserver);
        view.showInfo("Registered DriverNotificationObserver and OccupancyAuditLogObserver.");

        // Step 3: Policy 1 (StudentPermitPolicy) - Reserve STANDARD space
        view.showSection("STEP 3: Policy 1 (StudentPermitPolicy) - Reserve STANDARD Space (09:00-12:00)");
        controller.switchPolicy(new StudentPermitPolicy());
        Reservation studentRes = controller.reserveSpace("DRV-STU-1", "SP-STD-1", 9, 12);

        // Step 4: Invalid Case 1 (Time Overlap Conflict)
        view.showSection("STEP 4: Invalid Case 1 - Overlapping Slot (10:00-13:00 on SP-STD-1)");
        controller.reserveSpace("DRV-STU-1", "SP-STD-1", 10, 13);

        // Step 5: Invalid Case 2 (Category Rule Violation)
        view.showSection("STEP 5: Invalid Case 2 - Category Violation (Student booking PRIORITY SP-PRI-1)");
        controller.reserveSpace("DRV-STU-1", "SP-PRI-1", 13, 15);

        // Step 6: Policy 2 (StaffPriorityPolicy) - Reserve PRIORITY space
        view.showSection("STEP 6: Policy 2 (StaffPriorityPolicy) - Reserve PRIORITY Space (08:00-16:00)");
        controller.switchPolicy(new StaffPriorityPolicy());
        Reservation staffRes = controller.reserveSpace("DRV-STF-1", "SP-PRI-1", 8, 16);

        // Step 7: Policy 3 (VisitorHourlyPolicy) - Reserve VISITOR space
        view.showSection("STEP 7: Policy 3 (VisitorHourlyPolicy) - Reserve VISITOR Space (11:00-14:00)");
        controller.switchPolicy(new VisitorHourlyPolicy());
        controller.reserveSpace("DRV-VIS-1", "SP-VIS-1", 11, 14);

        // Also exercise Policy 4 (AccessiblePermitPolicy) briefly so every concrete strategy runs
        view.showSection("BONUS CHECK: Policy 4 (AccessiblePermitPolicy) - Reserve ACCESSIBLE Space (09:00-11:00)");
        controller.switchPolicy(new AccessiblePermitPolicy());
        controller.reserveSpace("DRV-ACC-1", "SP-ACC-1", 9, 11);

        // Step 8: State Transition & Capacity Release (Cancel & Re-book)
        view.showSection("STEP 8: State Transition & Capacity Release - Cancel Student Reservation & Re-book");
        if (studentRes != null) {
            controller.cancelReservation(studentRes.getReservationId());
        }
        controller.showAvailableSpaces();
        controller.switchPolicy(new StudentPermitPolicy());
        controller.reserveSpace("DRV-STU-1", "SP-STD-1", 9, 12);

        // Step 9: Invalid Case 3 (Invalid State Transition)
        view.showSection("STEP 9: Invalid Case 3 - Complete Already-Cancelled Reservation");
        if (studentRes != null) {
            controller.completeReservation(studentRes.getReservationId());
        }

        // Step 10: Completion & Audit Summary
        view.showSection("STEP 10: Complete Staff Reservation, Occupancy Audit & Command History");
        if (staffRes != null) {
            controller.completeReservation(staffRes.getReservationId());
        }
        controller.showReservations();
        controller.showAuditLog();
        controller.showCommandHistory();
    }
}
