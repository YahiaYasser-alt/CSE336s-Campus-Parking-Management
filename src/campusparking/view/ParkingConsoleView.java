package campusparking.view;

import campusparking.model.Driver;
import campusparking.model.ParkingSpace;
import campusparking.model.Reservation;

import java.util.List;

public class ParkingConsoleView {
    public void showBanner(String campusName) {
        System.out.println("==================================================");
        System.out.println("Campus Parking Management - " + campusName);
        System.out.println("==================================================");
    }

    public void showSection(String title) {
        System.out.println("\n--- " + title + " ---");
    }

    public void showInfo(String message) {
        System.out.println(message);
    }

    public void showPolicyChanged(String policyName) {
        System.out.println("Active policy: " + policyName);
    }

    public void showReservationSuccess(String action, Reservation reservation) {
        System.out.println("[OK] " + action + ": " + reservation);
    }

    public void showError(String errorMessage) {
        System.out.println("[REJECTED] " + errorMessage);
    }

    public void showSpaces(String header, List<ParkingSpace> spaces) {
        System.out.println(header + " (" + spaces.size() + "):");
        if (spaces.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (ParkingSpace space : spaces) {
            System.out.println("  - " + space);
        }
    }

    public void showDrivers(List<Driver> drivers) {
        System.out.println("Registered Drivers (" + drivers.size() + "):");
        for (Driver driver : drivers) {
            System.out.println("  - " + driver);
        }
    }

    public void showReservations(List<Reservation> reservations) {
        System.out.println("Reservations (" + reservations.size() + "):");
        if (reservations.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (Reservation reservation : reservations) {
            System.out.println("  - " + reservation);
        }
    }

    public void showAuditLog(List<String> entries) {
        System.out.println("Occupancy Audit Log (" + entries.size() + "):");
        if (entries.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (int i = 0; i < entries.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + entries.get(i));
        }
    }

    public void showCommandHistory(List<String> history) {
        System.out.println("Command History (" + history.size() + "):");
        if (history.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (int i = 0; i < history.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + history.get(i));
        }
    }

    public void showMenu(String currentPolicyName) {
        System.out.println("\n--------------------------------------------------");
        System.out.println("Menu (Active Policy: " + currentPolicyName + ")");
        System.out.println("1. View Available Spaces");
        System.out.println("2. Reserve Space");
        System.out.println("3. Cancel Reservation");
        System.out.println("4. Complete Reservation");
        System.out.println("5. View Audit Log");
        System.out.println("6. Undo Last Command");
        System.out.println("0. Exit");
        System.out.print("Select option: ");
    }

    public void showPolicyMenu() {
        System.out.println("Select Policy (0 to keep current):");
        System.out.println("1. StudentPermitPolicy (STANDARD, $2.0 flat)");
        System.out.println("2. StaffPriorityPolicy (STANDARD/PRIORITY, $0.0)");
        System.out.println("3. VisitorHourlyPolicy (VISITOR/STANDARD, $4.5/hr)");
        System.out.println("4. AccessiblePermitPolicy (ACCESSIBLE/STANDARD, $0.0)");
        System.out.print("Policy choice [0-4]: ");
    }

    public void showPrompt(String prompt) {
        System.out.print(prompt);
    }

    public void showExit() {
        System.out.println("Goodbye.");
    }
}
