package campusparking.controller;

import campusparking.command.CancelReservationCommand;
import campusparking.command.CommandInvoker;
import campusparking.command.CompleteReservationCommand;
import campusparking.command.ReserveSpaceCommand;
import campusparking.facade.CampusParkingFacade;
import campusparking.model.Driver;
import campusparking.model.ParkingSpace;
import campusparking.model.Reservation;
import campusparking.observer.OccupancyAuditLogObserver;
import campusparking.strategy.AccessiblePermitPolicy;
import campusparking.strategy.ParkingPolicyStrategy;
import campusparking.strategy.StaffPriorityPolicy;
import campusparking.strategy.StudentPermitPolicy;
import campusparking.strategy.VisitorHourlyPolicy;
import campusparking.view.ParkingConsoleView;

import java.util.Scanner;

public class ParkingController {
    private final CampusParkingFacade facade;
    private final CommandInvoker commandInvoker;
    private final ParkingConsoleView view;
    private final OccupancyAuditLogObserver auditObserver;

    public ParkingController(CampusParkingFacade facade,
                             CommandInvoker commandInvoker,
                             ParkingConsoleView view,
                             OccupancyAuditLogObserver auditObserver) {
        this.facade = facade;
        this.commandInvoker = commandInvoker;
        this.view = view;
        this.auditObserver = auditObserver;
    }

    public void registerDriver(Driver driver) {
        try {
            facade.registerDriver(driver);
        } catch (IllegalArgumentException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void addParkingSpace(ParkingSpace space) {
        try {
            facade.addParkingSpace(space);
        } catch (IllegalArgumentException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void switchPolicy(ParkingPolicyStrategy strategy) {
        try {
            facade.setPolicyStrategy(strategy);
            view.showPolicyChanged(strategy.getPolicyName());
        } catch (IllegalArgumentException ex) {
            view.showError(ex.getMessage());
        }
    }

    public Reservation reserveSpace(String driverId, String spaceId, int startHour, int endHour) {
        ReserveSpaceCommand command = new ReserveSpaceCommand(facade, driverId, spaceId, startHour, endHour);
        try {
            commandInvoker.executeCommand(command);
            Reservation created = command.getCreatedReservation();
            view.showReservationSuccess("Reservation Created", created);
            return created;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            view.showError(ex.getMessage());
            return null;
        }
    }

    public Reservation cancelReservation(String reservationId) {
        CancelReservationCommand command = new CancelReservationCommand(facade, reservationId);
        try {
            commandInvoker.executeCommand(command);
            Reservation updated = command.getUpdatedReservation();
            view.showReservationSuccess("Reservation Cancelled", updated);
            return updated;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            view.showError(ex.getMessage());
            return null;
        }
    }

    public Reservation completeReservation(String reservationId) {
        CompleteReservationCommand command = new CompleteReservationCommand(facade, reservationId);
        try {
            commandInvoker.executeCommand(command);
            Reservation updated = command.getUpdatedReservation();
            view.showReservationSuccess("Reservation Completed", updated);
            return updated;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            view.showError(ex.getMessage());
            return null;
        }
    }

    public void undoLastCommand() {
        try {
            commandInvoker.undoLastCommand();
            view.showInfo("Undo executed.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void showAvailableSpaces() {
        view.showSpaces("Available Parking Spaces", facade.getAvailableSpaces());
    }

    public void showAllSpaces() {
        view.showSpaces("All Parking Spaces", facade.getAllSpaces());
    }

    public void showDrivers() {
        view.showDrivers(facade.getAllDrivers());
    }

    public void showReservations() {
        view.showReservations(facade.getAllReservations());
    }

    public void showAuditLog() {
        view.showAuditLog(auditObserver.getAuditLog());
    }

    public void showCommandHistory() {
        view.showCommandHistory(commandInvoker.getCommandHistory());
    }

    public void runInteractiveMenu(Scanner scanner) {
        while (true) {
            view.showMenu(facade.getPolicyStrategy().getPolicyName());
            if (!scanner.hasNextLine()) {
                view.showExit();
                return;
            }
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> showAvailableSpaces();
                case "2" -> handleInteractiveReserve(scanner);
                case "3" -> handleInteractiveCancel(scanner);
                case "4" -> handleInteractiveComplete(scanner);
                case "5" -> showAuditLog();
                case "6" -> undoLastCommand();
                case "0" -> {
                    view.showExit();
                    return;
                }
                default -> view.showError("Invalid menu choice '" + choice + "'. Please select 0-6.");
            }
        }
    }

    private void handleInteractiveReserve(Scanner scanner) {
        showDrivers();
        showAllSpaces();
        view.showPolicyMenu();
        if (!scanner.hasNextLine()) {
            return;
        }
        String policyChoice = scanner.nextLine().trim();
        switch (policyChoice) {
            case "1" -> switchPolicy(new StudentPermitPolicy());
            case "2" -> switchPolicy(new StaffPriorityPolicy());
            case "3" -> switchPolicy(new VisitorHourlyPolicy());
            case "4" -> switchPolicy(new AccessiblePermitPolicy());
            case "0", "" -> view.showInfo("Keeping policy: " + facade.getPolicyStrategy().getPolicyName());
            default -> view.showError("Invalid policy selection. Keeping current policy.");
        }

        String driverId = readLine(scanner, "Driver ID (e.g., DRV-STU-1): ");
        String spaceId = readLine(scanner, "Space ID (e.g., SP-STD-1): ");
        Integer startHour = readInt(scanner, "Start hour (0-23): ");
        Integer endHour = readInt(scanner, "End hour (1-24): ");
        if (driverId == null || spaceId == null || startHour == null || endHour == null) {
            return;
        }
        reserveSpace(driverId, spaceId, startHour, endHour);
    }

    private void handleInteractiveCancel(Scanner scanner) {
        showReservations();
        String reservationId = readLine(scanner, "Reservation ID to cancel: ");
        if (reservationId != null) {
            cancelReservation(reservationId);
        }
    }

    private void handleInteractiveComplete(Scanner scanner) {
        showReservations();
        String reservationId = readLine(scanner, "Reservation ID to complete: ");
        if (reservationId != null) {
            completeReservation(reservationId);
        }
    }

    private String readLine(Scanner scanner, String prompt) {
        view.showPrompt(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private Integer readInt(Scanner scanner, String prompt) {
        String raw = readLine(scanner, prompt);
        if (raw == null) {
            return null;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            view.showError("Invalid integer input: '" + raw + "'.");
            return null;
        }
    }
}
