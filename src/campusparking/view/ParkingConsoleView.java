package campusparking.view;

import campusparking.model.Driver;
import campusparking.model.ParkingSpace;
import campusparking.model.Reservation;

import java.util.List;

public class ParkingConsoleView {
    private static final String DIVIDER = "================================================================================";
    private static final String SUB_DIVIDER = "--------------------------------------------------------------------------------";

    public void showBanner(String campusName) {
        System.out.println(DIVIDER);
        System.out.println("  CSE336s Software Design Patterns (Fall 2026)");
        System.out.println("  Scenario C: Campus Parking Management - " + campusName);
        System.out.println(DIVIDER);
    }

    public void showSection(String title) {
        System.out.println();
        System.out.println(SUB_DIVIDER);
        System.out.println("  " + title);
        System.out.println(SUB_DIVIDER);
    }

    public void showInfo(String message) {
        System.out.println("  [INFO] " + message);
    }

    public void showPolicyChanged(String policyName) {
        System.out.println("  [POLICY] Active strategy switched to: " + policyName);
    }

    public void showReservationSuccess(String action, Reservation reservation) {
        System.out.println("  [OK] " + action + ": " + reservation);
    }

    public void showError(String errorMessage) {
        System.out.println("  [REJECTED] " + errorMessage);
    }

    public void showSpaces(String header, List<ParkingSpace> spaces) {
        System.out.println("  " + header + " (" + spaces.size() + "):");
        if (spaces.isEmpty()) {
            System.out.println("    (none)");
            return;
        }
        for (ParkingSpace space : spaces) {
            System.out.println("    - " + space);
        }
    }

    public void showDrivers(List<Driver> drivers) {
        System.out.println("  Registered Drivers (" + drivers.size() + "):");
        for (Driver driver : drivers) {
            System.out.println("    - " + driver);
        }
    }

    public void showReservations(List<Reservation> reservations) {
        System.out.println("  Current Reservations (" + reservations.size() + "):");
        if (reservations.isEmpty()) {
            System.out.println("    (none)");
            return;
        }
        for (Reservation reservation : reservations) {
            System.out.println("    - " + reservation);
        }
    }

    public void showAuditLog(List<String> entries) {
        System.out.println("  Occupancy Audit Log (" + entries.size() + " entries):");
        if (entries.isEmpty()) {
            System.out.println("    (no events recorded)");
            return;
        }
        for (int i = 0; i < entries.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + entries.get(i));
        }
    }

    public void showCommandHistory(List<String> history) {
        System.out.println("  Command Execution History (" + history.size() + " commands):");
        if (history.isEmpty()) {
            System.out.println("    (no commands executed)");
            return;
        }
        for (int i = 0; i < history.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + history.get(i));
        }
    }

    public void showMenu(String currentPolicyName) {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("  INTERACTIVE PARKING CONSOLE (Active Policy: " + currentPolicyName + ")");
        System.out.println(DIVIDER);
        System.out.println("  1. View Available Spaces");
        System.out.println("  2. Reserve Space");
        System.out.println("  3. Cancel Reservation");
        System.out.println("  4. Complete Reservation");
        System.out.println("  5. View Audit Log");
        System.out.println("  0. Exit");
        System.out.print("  Select an option: ");
    }

    public void showPolicyMenu() {
        System.out.println("  Select Policy Strategy (or 0 to keep current):");
        System.out.println("    1. StudentPermitPolicy (STANDARD only, $2.00 flat)");
        System.out.println("    2. StaffPriorityPolicy (STANDARD/PRIORITY, $0.00 subsidized)");
        System.out.println("    3. VisitorHourlyPolicy (VISITOR/STANDARD, $4.50/hr)");
        System.out.println("    4. AccessiblePermitPolicy (ACCESSIBLE/STANDARD, $0.00 exempt)");
        System.out.print("  Policy choice [0-4]: ");
    }

    public void showPrompt(String prompt) {
        System.out.print("  " + prompt);
    }

    public void showExit() {
        System.out.println("  Exiting Campus Parking Management System. Goodbye.");
    }
}
