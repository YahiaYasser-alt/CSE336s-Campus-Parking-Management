# Campus Parking Management System (Scenario C)

**Course:** CSE336s Software Design Patterns — Fall 2026  
**Assigned Scenario:** Scenario C — Campus Parking Management  
**Java Version:** Java 17+ (zero external libraries; Apache NetBeans project)

## Team Members
| # | Student Name | Student ID | Assigned Patterns & Modules |
|---|---|---|---|
| 1 | Yahia Yasser Fathy | `2301185` | **MVC** (`model`, `view`, `controller`) & **Simple Factory** (`SpaceFactory`) |
| 2 | Abdelrahman Khaled Aboellel | `2300818` | **Command** (`command`, `NoCommand`, `CommandInvoker`) & **Singleton** (`ParkingConfiguration`) |
| 3 | Ahmed Ashraf Ahmed | `2300161` | **Facade** (`facade`) & **Observer** (`observer`) |
| 4 | Basil Sherif Talaat | `2300045` | **State** (`state`) & **Strategy** (`strategy`) |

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
│       ├── command/      # ParkingCommand, NoCommand, CommandInvoker, 3 concrete commands
│       ├── controller/   # ParkingController (MVC Controller)
│       ├── facade/       # CampusParkingFacade, DriverRegistry, SpaceInventory, ConflictValidator
│       ├── model/        # Driver, Vehicle, ParkingSpace, Reservation, DriverCategory, SpaceCategory
│       ├── observer/     # ParkingSubject, ParkingObserver, DriverNotificationObserver, OccupancyAuditLogObserver
│       ├── state/        # ReservationState, ActiveState, CompletedState, CancelledState
│       ├── strategy/     # ParkingPolicyStrategy + 4 concrete permit policies
│       ├── support/      # ParkingConfiguration (Singleton), SpaceFactory (Simple Factory)
│       └── view/         # ParkingConsoleView (MVC View)
├── uml/
│   ├── class_diagram.puml
│   └── class_diagram.svg
├── DESIGN_REPORT.pdf
└── README.md
```

---

## Design Patterns Implemented
- **Compulsory Patterns (3):**
  1. **MVC** (`model` + `facade`, `view`, `controller`)
  2. **Strategy** (`StudentPermitPolicy`, `StaffPriorityPolicy`, `VisitorHourlyPolicy`, `AccessiblePermitPolicy`)
  3. **Observer** (`ParkingSubject`, `ParkingObserver`, `DriverNotificationObserver`, `OccupancyAuditLogObserver`)
- **Additional Patterns (3, including 2 Breadth Patterns):**
  4. **State** *(Breadth #1)* (`ReservationState`, `ActiveState`, `CompletedState`, `CancelledState`)
  5. **Command** *(Breadth #2)* (`ParkingCommand`, `NoCommand`, `CommandInvoker`, `ReserveSpaceCommand`, `CancelReservationCommand`, `CompleteReservationCommand`)
  6. **Facade** (`CampusParkingFacade` over `DriverRegistry`, `SpaceInventory`, `ConflictValidator`)
- **Supporting Concepts (2, separate from the 6 core patterns):**
  7. **Singleton** (`ParkingConfiguration` — lazy `synchronized getInstance()`)
  8. **Simple Factory** (`SpaceFactory` — category validation and default zone `A/B/C/A`)

---

## How to Compile and Run

### Option 1: Command Line (`javac` / `java`)
Windows PowerShell:
```powershell
mkdir out
javac -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java -cp out campusparking.Main
```

Linux / macOS:
```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out campusparking.Main
```

### Option 2: Apache NetBeans
1. Select **File -> Open Project...** and open the repository folder.
2. Press **Clean and Build (Shift+F11)**, then **Run Project (F6)**.

---

## Demo Sequence
Running `campusparking.Main` executes four sections automatically:
1. **Setup:** Configures `ParkingConfiguration`, attaches both observers, creates 5 sample spaces via `SpaceFactory`, and registers 4 drivers.
2. **Bookings and Policy Checks:** Student reserves `SP-STD-1` (9:00-12:00, `$2.0`); tests overlap conflict (10:00-13:00) and category violation (`SP-PRI-1`); swaps policies at runtime for Staff (`$0.0`), Visitor (`$13.5`), and Accessible (`$0.0`).
3. **State Transitions and Undo:** Cancels the student booking and re-books 9:00-12:00; attempts completing the cancelled booking (`IllegalStateException`); completes the staff booking; reserves `SP-STD-2` and runs `undoLastCommand()` twice (cancel + `NoCommand`).
4. **Summary:** Prints final reservations, audit log, and command history, then launches the interactive menu (`1` View Available Spaces, `2` Reserve Space, `3` Cancel Reservation, `4` Complete Reservation, `5` View Audit Log, `6` Undo Last Command, `0` Exit).
