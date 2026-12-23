# Campus Parking Management System (Scenario C)

**Course:** CSE336s Software Design Patterns — Fall 2026  
**Assigned Scenario:** Scenario C — Campus Parking Management  
**Team ID:** `Team-C-XX` *(update before submission)*  
**Java Version:** Java 17+ (tested on OpenJDK 21 LTS; zero external libraries)

## Team Members
| # | Student Name | Student ID | Primary Focus |
|---|---|---|---|
| 1 | Member 1 *(Placeholder)* | `2026XXXX` | MVC Architecture & `CampusParkingFacade` |
| 2 | Member 2 *(Placeholder)* | `2026XXXX` | Strategy Pattern & Policy Validation |
| 3 | Member 3 *(Placeholder)* | `2026XXXX` | State Pattern & Reservation Lifecycle |
| 4 | Member 4 *(Placeholder)* | `2026XXXX` | Command Pattern & `CommandInvoker` |
| 5 | Member 5 *(Placeholder)* | `2026XXXX` | Observer Pattern, Supporting Utilities & UML/Report |

---

## Project Structure
```text
Project/
├── build.xml
├── manifest.mf
├── nbproject/
│   ├── project.xml
│   └── project.properties
├── src/
│   └── campusparking/
│       ├── Main.java
│       ├── command/          # Command pattern (ParkingCommand, concrete commands, CommandInvoker)
│       ├── controller/       # MVC Controller (ParkingController)
│       ├── facade/           # Facade & subsystem (CampusParkingFacade, DriverRegistry, SpaceInventory, ConflictValidator)
│       ├── model/            # MVC Model entities & enums (Driver, Vehicle, ParkingSpace, Reservation, categories)
│       ├── observer/         # Observer pattern (ParkingSubject, ParkingObserver, DriverNotificationObserver, OccupancyAuditLogObserver)
│       ├── state/            # State pattern (ReservationState, ActiveState, CompletedState, CancelledState)
│       ├── strategy/         # Strategy pattern (ParkingPolicyStrategy + 4 concrete policies)
│       ├── support/          # Supporting concepts (ParkingConfiguration Singleton, SpaceFactory Simple Factory)
│       └── view/             # MVC View (ParkingConsoleView)
├── uml/
│   └── class_diagram.puml
├── README.md
└── DESIGN_REPORT.md
```

---

## Architecture & Patterns Implemented
- **Compulsory Patterns (3):**
  1. **MVC (`model` + `facade`, `view`, `controller`):** Separates domain entities/business services, console presentation, and request dispatch.
  2. **Strategy (`campusparking.strategy`):** Dynamically swaps eligibility and fee policies (`StudentPermitPolicy`, `StaffPriorityPolicy`, `VisitorHourlyPolicy`, `AccessiblePermitPolicy`) on `CampusParkingFacade`.
  3. **Observer (`campusparking.observer`):** Broadcasts `CREATED`, `CANCELLED`, and `COMPLETED` reservation events to `DriverNotificationObserver` and `OccupancyAuditLogObserver`.
- **Additional Patterns (3, including 2 Breadth Patterns):**
  4. **State (`campusparking.state` — Breadth #1):** `ReservationState`, `ActiveState`, `CompletedState`, `CancelledState` (each concrete state holds a reference to `Reservation` and enforces `ACTIVE -> COMPLETED | CANCELLED` transitions).
  5. **Command (`campusparking.command` — Breadth #2):** `ParkingCommand` (`execute()`, `undo()`, `getDescription()`), `NoCommand` (Null Object), `ReserveSpaceCommand`, `CancelReservationCommand`, `CompleteReservationCommand`, and `CommandInvoker` (one-level undo + command history).
  6. **Facade (`campusparking.facade`):** Shields `ParkingController` and commands behind `CampusParkingFacade` over `DriverRegistry`, `SpaceInventory`, `ConflictValidator`, policies, state transitions, and observers.
- **Supporting Course Concepts (2):**
  7. **Singleton (`ParkingConfiguration`):** Holds global `campusName` and `visitorParkingEnabled` settings.
  8. **Simple Factory (`SpaceFactory`):** Centralizes validated `ParkingSpace` creation.

---

## How to Compile and Run

### Option 1: Command Line (`javac` / `java`)
From the project root directory:

```bash
# Windows PowerShell / CMD
mkdir out
javac -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java -cp out campusparking.Main
```

Or on Linux/macOS:
```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out campusparking.Main
```

### Option 2: Apache NetBeans
1. Open NetBeans and select **File -> Open Project...**.
2. Choose the `Project` folder (detected as `CampusParkingManagement` via `nbproject/`).
3. Click **Clean and Build (Shift+F11)** and then **Run Project (F6)** (`campusparking.Main` is configured as the main class).

---

## Exact 10-Step Demonstration Sequence
When `campusparking.Main` runs, it automatically executes the full Scenario C walkthrough before launching the interactive console menu:

1. **Initialize Sample Data:** Creates 5 parking spaces across `STANDARD`, `PRIORITY`, `VISITOR`, and `ACCESSIBLE` categories using `SpaceFactory`, and registers 4 drivers (`STUDENT`, `STAFF`, `VISITOR`, `ACCESSIBLE`).
2. **Register Observers:** Attaches `DriverNotificationObserver` and `OccupancyAuditLogObserver` to `CampusParkingFacade`.
3. **Policy 1 (`StudentPermitPolicy`):** Books `SP-STD-1` (`STANDARD`) for student `DRV-STU-1` (`09:00–12:00`) via `ReserveSpaceCommand` ($2.00 flat fee) and triggers observer alerts.
4. **Invalid Case 1 (Time Overlap Conflict):** Attempts to book `SP-STD-1` for `10:00–13:00` and catches the overlap rejection cleanly.
5. **Invalid Case 2 (Category Rule Violation):** Attempts to book `PRIORITY` space `SP-PRI-1` under `StudentPermitPolicy` and displays the policy rejection.
6. **Policy 2 (`StaffPriorityPolicy`):** Switches strategy dynamically and books `SP-PRI-1` (`PRIORITY`) for staff member `DRV-STF-1` (`08:00–16:00`, $0.00 subsidized fee).
7. **Policy 3 (`VisitorHourlyPolicy`):** Switches strategy dynamically and books `SP-VIS-1` (`VISITOR`) for visitor `DRV-VIS-1` (`11:00–14:00`, $13.50 hourly fee) — plus a bonus check of `AccessiblePermitPolicy` on `SP-ACC-1`.
8. **State Transition & Capacity Release:** Cancels the student reservation via `CancelReservationCommand` (`ActiveState -> CancelledState`), confirms space release and observer alerts, switches back to `StudentPermitPolicy`, and re-books the freed `09:00–12:00` slot.
9. **Invalid Case 3 (Invalid State Transition):** Attempts to complete the already-cancelled reservation via `CompleteReservationCommand` and demonstrates `CancelledState` throwing `IllegalStateException`.
10. **Completion & Audit Summary:** Completes the staff reservation (`ActiveState -> CompletedState`), prints the `OccupancyAuditLogObserver` metrics and `CommandInvoker` execution history, and opens the interactive menu:
    - `1. View Available Spaces`
    - `2. Reserve Space`
    - `3. Cancel Reservation`
    - `4. Complete Reservation`
    - `5. View Audit Log`
    - `6. Undo Last Command`
    - `0. Exit`
