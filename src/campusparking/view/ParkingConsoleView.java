package campusparking.view;

import campusparking.model.Driver;
import campusparking.model.ParkingSpace;
import campusparking.model.Reservation;

import java.util.List;

public class ParkingConsoleView {
    public void showBanner(String campusName) {
        System.out.println("Campus Parking Management - " + campusName);
        System.out.println("----------------------------------------");
    }

    public void showSection(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    public void showInfo(String message) {
        System.out.println(message);
    }

    public void showPolicyChanged(String policyName) {
        System.out.println("Policy -> " + policyName);
    }

    public void showReservationSuccess(String action, Reservation reservation) {
        System.out.println(action + ": " + reservation);
        System.out.println();
    }

    public void showError(String errorMessage) {
        System.out.println("Error: " + errorMessage);
        System.out.println();
    }

    public void showSpaces(String header, List<ParkingSpace> spaces) {
        System.out.println(header + " (" + spaces.size() + "):");
        if (spaces.isEmpty()) {
            System.out.println("  none");
        } else {
            for (ParkingSpace space : spaces) {
                System.out.println("  - " + space);
            }
        }
        System.out.println();
    }

    public void showDrivers(List<Driver> drivers) {
        System.out.println("Drivers (" + drivers.size() + "):");
        if (drivers.isEmpty()) {
            System.out.println("  none");
        } else {
            for (Driver driver : drivers) {
                System.out.println("  - " + driver);
            }
        }
        System.out.println();
    }

    public void showReservations(List<Reservation> reservations) {
        System.out.println("Reservations (" + reservations.size() + "):");
        if (reservations.isEmpty()) {
            System.out.println("  none");
        } else {
            for (Reservation reservation : reservations) {
                System.out.println("  - " + reservation);
            }
        }
        System.out.println();
    }

    public void showAuditLog(List<String> entries) {
        System.out.println("Audit Log (" + entries.size() + "):");
        if (entries.isEmpty()) {
            System.out.println("  none");
        } else {
            for (int i = 0; i < entries.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + entries.get(i));
            }
        }
        System.out.println();
    }

    public void showCommandHistory(List<String> history) {
        System.out.println("Command History (" + history.size() + "):");
        if (history.isEmpty()) {
            System.out.println("  none");
        } else {
            for (int i = 0; i < history.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + history.get(i));
            }
        }
        System.out.println();
    }

    public void showMenu(String currentPolicyName) {
        System.out.println("=== Menu (Policy: " + currentPolicyName + ") ===");
        System.out.println("1. View Available Spaces");
        System.out.println("2. Reserve Space");
        System.out.println("3. Cancel Reservation");
        System.out.println("4. Complete Reservation");
        System.out.println("5. View Audit Log");
        System.out.println("6. Undo Last Command");
        System.out.println("0. Exit");
        System.out.print("Choice: ");
    }

    public void showPolicyMenu() {
        System.out.println("Select Policy (0 to keep current):");
        System.out.println("1. StudentPermitPolicy (STANDARD, $2.0 flat)");
        System.out.println("2. StaffPriorityPolicy (STANDARD/PRIORITY, $0.0)");
        System.out.println("3. VisitorHourlyPolicy (VISITOR/STANDARD, $4.5/hr)");
        System.out.println("4. AccessiblePermitPolicy (ACCESSIBLE/STANDARD, $0.0)");
        System.out.print("Policy [0-4]: ");
    }

    public void showPrompt(String prompt) {
        System.out.print(prompt);
    }

    public void showExit() {
        System.out.println("Exiting...");
    }
}
