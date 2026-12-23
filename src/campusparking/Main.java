package campusparking;

import campusparking.command.CommandInvoker;
import campusparking.controller.ParkingController;
import campusparking.facade.CampusParkingFacade;
import campusparking.model.*;
import campusparking.observer.*;
import campusparking.strategy.*;
import campusparking.support.ParkingConfiguration;
import campusparking.support.SpaceFactory;
import campusparking.view.ParkingConsoleView;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ParkingConfiguration config = ParkingConfiguration.getInstance();
        config.setCampusName("Main Campus");

        CampusParkingFacade facade = new CampusParkingFacade(new StudentPermitPolicy());
        ParkingConsoleView view = new ParkingConsoleView();
        OccupancyAuditLogObserver auditLog = new OccupancyAuditLogObserver();
        ParkingController controller = new ParkingController(facade, new CommandInvoker(), view, auditLog);

        facade.registerObserver(new DriverNotificationObserver());
        facade.registerObserver(auditLog);

        view.showBanner(config.getCampusName());

        view.showSection("Setup");
        controller.addParkingSpace(SpaceFactory.createSpace("SP-STD-1", "A", SpaceCategory.STANDARD));
        controller.addParkingSpace(SpaceFactory.createSpace("SP-STD-2", "A", SpaceCategory.STANDARD));
        controller.addParkingSpace(SpaceFactory.createSpace("SP-PRI-1", "B", SpaceCategory.PRIORITY));
        controller.addParkingSpace(SpaceFactory.createSpace("SP-VIS-1", "C", SpaceCategory.VISITOR));
        controller.addParkingSpace(SpaceFactory.createSpace("SP-ACC-1", "A", SpaceCategory.ACCESSIBLE));

        controller.registerDriver(new Driver("DRV-STU-1", "Omar Hassan", DriverCategory.STUDENT, new Vehicle("ABC-123", "Sedan")));
        controller.registerDriver(new Driver("DRV-STF-1", "Dr. Nadia Karim", DriverCategory.STAFF, new Vehicle("STF-778", "SUV")));
        controller.registerDriver(new Driver("DRV-VIS-1", "Youssef Adel", DriverCategory.VISITOR, new Vehicle("VIS-404", "Hatchback")));
        controller.registerDriver(new Driver("DRV-ACC-1", "Salma Tarek", DriverCategory.ACCESSIBLE, new Vehicle("ACC-901", "Crossover")));

        controller.showAllSpaces();
        controller.showDrivers();

        view.showSection("Bookings and Policy Checks");
        view.showInfo("[Student books SP-STD-1, 9:00-12:00]");
        Reservation studentRes = controller.reserveSpace("DRV-STU-1", "SP-STD-1", 9, 12);

        view.showInfo("[Overlap test: SP-STD-1, 10:00-13:00]");
        controller.reserveSpace("DRV-STU-1", "SP-STD-1", 10, 13);

        view.showInfo("[Category test: Student -> SP-PRI-1]");
        controller.reserveSpace("DRV-STU-1", "SP-PRI-1", 13, 15);

        view.showInfo("[Staff books SP-PRI-1, 8:00-16:00]");
        controller.switchPolicy(new StaffPriorityPolicy());
        Reservation staffRes = controller.reserveSpace("DRV-STF-1", "SP-PRI-1", 8, 16);

        view.showInfo("[Visitor books SP-VIS-1, 11:00-14:00]");
        controller.switchPolicy(new VisitorHourlyPolicy());
        controller.reserveSpace("DRV-VIS-1", "SP-VIS-1", 11, 14);

        view.showInfo("[Accessible books SP-ACC-1, 9:00-11:00]");
        controller.switchPolicy(new AccessiblePermitPolicy());
        controller.reserveSpace("DRV-ACC-1", "SP-ACC-1", 9, 11);

        view.showSection("State Transitions and Undo");
        view.showInfo("[Cancel student booking and re-book 9:00-12:00]");
        controller.cancelReservation(studentRes.getReservationId());
        controller.switchPolicy(new StudentPermitPolicy());
        controller.reserveSpace("DRV-STU-1", "SP-STD-1", 9, 12);

        view.showInfo("[Try completing already-cancelled booking]");
        controller.completeReservation(studentRes.getReservationId());

        view.showInfo("[Complete staff booking]");
        controller.completeReservation(staffRes.getReservationId());

        view.showInfo("[Undo test on SP-STD-2 (undo twice for NoCommand)]");
        controller.reserveSpace("DRV-STU-1", "SP-STD-2", 14, 16);
        controller.undoLastCommand();
        controller.undoLastCommand();

        view.showSection("Summary");
        controller.showReservations();
        controller.showAuditLog();
        controller.showCommandHistory();

        Scanner scanner = new Scanner(System.in);
        controller.runInteractiveMenu(scanner);
        scanner.close();
    }
}
