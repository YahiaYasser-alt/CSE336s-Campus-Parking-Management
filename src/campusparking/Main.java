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

        view.showBanner(config.getCampusName());

        view.showSection("Step 1: Initialize Spaces & Drivers");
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

        view.showSection("Step 2: Register Observers");
        facade.registerObserver(driverObserver);
        facade.registerObserver(auditObserver);
        view.showInfo("Registered DriverNotificationObserver and OccupancyAuditLogObserver.");

        view.showSection("Step 3: StudentPermitPolicy (09:00-12:00)");
        controller.switchPolicy(new StudentPermitPolicy());
        Reservation studentRes = controller.reserveSpace("DRV-STU-1", "SP-STD-1", 9, 12);

        view.showSection("Step 4: Invalid Case - Overlapping Slot");
        controller.reserveSpace("DRV-STU-1", "SP-STD-1", 10, 13);

        view.showSection("Step 5: Invalid Case - Category Violation");
        controller.reserveSpace("DRV-STU-1", "SP-PRI-1", 13, 15);

        view.showSection("Step 6: StaffPriorityPolicy (08:00-16:00)");
        controller.switchPolicy(new StaffPriorityPolicy());
        Reservation staffRes = controller.reserveSpace("DRV-STF-1", "SP-PRI-1", 8, 16);

        view.showSection("Step 7: VisitorHourlyPolicy (11:00-14:00)");
        controller.switchPolicy(new VisitorHourlyPolicy());
        controller.reserveSpace("DRV-VIS-1", "SP-VIS-1", 11, 14);

        view.showSection("Bonus Check: AccessiblePermitPolicy (09:00-11:00)");
        controller.switchPolicy(new AccessiblePermitPolicy());
        controller.reserveSpace("DRV-ACC-1", "SP-ACC-1", 9, 11);

        view.showSection("Step 8: Cancel Student Reservation & Re-book");
        if (studentRes != null) {
            controller.cancelReservation(studentRes.getReservationId());
        }
        controller.showAvailableSpaces();
        controller.switchPolicy(new StudentPermitPolicy());
        controller.reserveSpace("DRV-STU-1", "SP-STD-1", 9, 12);

        view.showSection("Step 9: Invalid Case - Complete Cancelled Reservation");
        if (studentRes != null) {
            controller.completeReservation(studentRes.getReservationId());
        }

        view.showSection("Step 10: Complete Staff Reservation & Summaries");
        if (staffRes != null) {
            controller.completeReservation(staffRes.getReservationId());
        }

        view.showSection("Bonus Check: Undo Last Command & NoCommand");
        controller.switchPolicy(new StudentPermitPolicy());
        controller.reserveSpace("DRV-STU-1", "SP-STD-2", 14, 16);
        controller.undoLastCommand();
        controller.undoLastCommand();

        controller.showReservations();
        controller.showAuditLog();
        controller.showCommandHistory();

        try (Scanner scanner = new Scanner(System.in)) {
            controller.runInteractiveMenu(scanner);
        }
    }
}
