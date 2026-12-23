# Design Report — Scenario C: Campus Parking Management

**Course:** CSE336s Software Design Patterns (Fall 2026)  
**Technology:** Pure Java (Java 17+ compatible, zero external dependencies)  
**Architecture:** MVC + Facade + Strategy + Observer + State + Command (supported by Singleton & Simple Factory)

---

## 1. Problem Overview & Scope

University campuses manage limited parking capacity across multiple user groups—students, faculty/staff, campus visitors, and accessible-permit holders—each governed by distinct space-eligibility rules and fee models. A naive procedural implementation typically mixes console I/O, policy conditionals, time-overlap validation, state flags, and notification prints inside one monolithic manager class. That tight coupling makes adding a new permit tier, auditing occupancy changes, or preventing invalid reservation transitions error-prone.

The **Campus Parking Management System (Scenario C)** solves this in-memory using pure object-oriented Java. Its functional scope covers:

- **Resource & Driver Management:** Tracking `ParkingSpace` zones/categories (`STANDARD`, `PRIORITY`, `VISITOR`, `ACCESSIBLE`) and `Driver` profiles (`STUDENT`, `STAFF`, `VISITOR`, `ACCESSIBLE`) paired with `Vehicle` details.
- **Time-Slotted Reservations:** Booking integer hour windows (`startHour` to `endHour` within `0..24`) and rejecting overlapping `ACTIVE` bookings on the same space (`startHour < existing.endHour && endHour > existing.startHour`).
- **Dynamic Policy Enforcement:** Enforcing space-category eligibility and fee calculation rules that can be switched at runtime without modifying reservation orchestration.
- **Reservation Lifecycle & Capacity Release:** Transitioning reservations from `ACTIVE` to `COMPLETED` or `CANCELLED`, releasing spaces immediately upon termination, and rejecting operations on already-terminated bookings.
- **Event Broadcasting & Command Auditing:** Notifying drivers and logging occupancy ratios (`availableSpaces / totalSpaces`) whenever reservation state changes, while maintaining an auditable command execution log.

Out of scope by specification: databases, network APIs, payment gateways, license-plate recognition hardware, and GUI frameworks.

---

## 2. The Six Design Problems & Chosen Patterns

Each of the six required patterns addresses a concrete design problem in the parking domain and is actively executed at runtime.

### 2.1 Separating Presentation, Dispatch, and Business State — **MVC**
- **Design Problem:** Console formatting, interactive menu prompts, and exception rendering change independently of parking allocation rules and reservation records. Mixing `Scanner` or `System.out.println` into `Reservation` or `ParkingSpace` makes domain classes untestable and tightly bound to the CLI.
- **Chosen Solution:** Strict **Model-View-Controller** separation:
  - **Model (`campusparking.model` + `campusparking.facade`):** Pure domain entities (`ParkingSpace`, `Driver`, `Vehicle`, `Reservation`), enums, and services (`CampusParkingFacade`, `DriverRegistry`, `SpaceInventory`, `ConflictValidator`) with zero `System.out.println` calls.
  - **View (`campusparking.view.ParkingConsoleView`):** Renders tables, menus, policy notices, audit summaries, and error messages without mutating model state or enforcing business rules.
  - **Controller (`campusparking.controller.ParkingController`):** Accepts demo and menu actions, instantiates `ParkingCommand` objects, executes them via `CommandInvoker`, catches `IllegalArgumentException` / `IllegalStateException`, and forwards results or errors to `ParkingConsoleView`.

### 2.2 Interchangeable Eligibility and Pricing Rules — **Strategy**
- **Design Problem:** Student flat-rate permits, subsidized staff priority permits, hourly visitor fees, and fee-exempt accessible permits differ in both *which space categories are allowed* and *how fees are calculated*. Hardcoding `if/else` chains inside `reserveSpace()` violates the Open-Closed Principle.
- **Chosen Solution:** The **Strategy** pattern (`campusparking.strategy`):
  - `ParkingPolicyStrategy` defines `isEligible(Driver, ParkingSpace)` and `calculateFee(Driver, ParkingSpace, int durationHours)`.
  - Concrete strategies implement isolated rules:
    - `StudentPermitPolicy`: `STUDENT` drivers in `STANDARD` spaces only; flat `$2.00` session fee.
    - `StaffPriorityPolicy`: `STAFF` drivers in `STANDARD` or `PRIORITY` spaces; `$0.00` subsidized permit fee.
    - `VisitorHourlyPolicy`: `VISITOR` drivers in `VISITOR` or `STANDARD` spaces (when `ParkingConfiguration` enables visitor parking); `$4.50/hour`.
    - `AccessiblePermitPolicy`: `ACCESSIBLE` drivers in `ACCESSIBLE` or `STANDARD` spaces; `$0.00` fee-exempt.
  - `CampusParkingFacade` holds a `ParkingPolicyStrategy` reference and exposes `setPolicyStrategy(ParkingPolicyStrategy)` so policies swap cleanly at runtime.

### 2.3 Decoupled Event Reactions and Occupancy Tracking — **Observer**
- **Design Problem:** Creating, cancelling, or completing a reservation must trigger multiple independent side effects—sending a driver confirmation/alert and recording an occupancy audit entry (`availableSpaces / totalSpaces`). Embedding notification and audit logic directly inside `CampusParkingFacade` couples the booking engine to every downstream consumer.
- **Chosen Solution:** The **Observer** pattern (`campusparking.observer`):
  - `ParkingSubject` defines `registerObserver`, `removeObserver`, and `notifyObservers`.
  - `CampusParkingFacade` implements `ParkingSubject` and broadcasts `"CREATED"`, `"CANCELLED"`, and `"COMPLETED"` events alongside live occupancy counts.
  - `DriverNotificationObserver` formats and outputs driver-facing booking, cancellation, and completion alerts.
  - `OccupancyAuditLogObserver` records structured audit entries (`availableSpaces / totalSpaces` and occupancy percentage) into an internal history list exposed to the controller/view.

### 2.4 Enforcing Reservation Lifecycle Transitions — **State (Breadth Pattern #1)**
- **Design Problem:** A reservation behaves differently depending on its lifecycle phase. An `ACTIVE` reservation can be completed or cancelled (releasing its parking space), whereas a `COMPLETED` or `CANCELLED` reservation must reject any further state transitions. Checking `String` or `enum` status flags with repeated conditionals across methods scatters lifecycle rules.
- **Chosen Solution:** The **State** pattern (`campusparking.state`):
  - `Reservation` holds `private ReservationState state` (initialized to `new ActiveState(this)`) and delegates `complete()` and `cancel()` directly to the current state object.
  - Each concrete state (`ActiveState`, `CompletedState`, `CancelledState`) holds `private final Reservation reservation` passed to its constructor.
  - `ActiveState` marks the associated `ParkingSpace` available and transitions `Reservation` to `new CompletedState(reservation)` or `new CancelledState(reservation)`.
  - `CompletedState` and `CancelledState` reject both `complete()` and `cancel()` by throwing `IllegalStateException("Reservation is already COMPLETED.")` or `IllegalStateException("Reservation is already CANCELLED.")`.

### 2.5 Encapsulating User Operations and Execution History — **Command (Breadth Pattern #2)**
- **Design Problem:** User actions (`reserve`, `cancel`, `complete`) should be decoupled from the controller so that requests can be dispatched uniformly, logged with parameters and outcomes, and extended without bloating controller methods.
- **Chosen Solution:** The **Command** pattern (`campusparking.command`):
  - `ParkingCommand` declares `execute()`, `undo()`, and `getDescription()`.
  - `NoCommand` implements the Null Object pattern so `CommandInvoker` avoids null checks when no command is loaded or undo is pressed twice.
  - `ReserveSpaceCommand`, `CancelReservationCommand`, and `CompleteReservationCommand` bind the target parameters to `CampusParkingFacade` (`ReserveSpaceCommand.undo()` cancels the created active reservation, while terminal cancel/complete commands reject undo with `IllegalStateException`).
  - `CommandInvoker` maintains `command`, `lastCommand` (initialized to `new NoCommand()`), and `commandHistory`, executing commands via `executeCommand(ParkingCommand)` and supporting one-level undo via `undoLastCommand()`.

### 2.6 Simplifying Subsystem Coordination — **Facade**
- **Design Problem:** Completing a single parking operation requires coordinating five internal collaborators: `DriverRegistry` (driver lookup), `SpaceInventory` (space lookup and availability counts), `ConflictValidator` (time-window and overlap detection), `ParkingPolicyStrategy` (eligibility and fee calculation), `Reservation` state transitions, and `ParkingObserver` notifications. Exposing all of these to `ParkingController` and commands creates high coupling.
- **Chosen Solution:** `CampusParkingFacade` (`campusparking.facade`) provides a concise, cohesive API (`registerDriver`, `addParkingSpace`, `setPolicyStrategy`, `getAvailableSpaces`, `reserveSpace`, `cancelReservation`, `completeReservation`) that coordinates the entire subsystem behind a single entry point.

### 2.7 Supporting Course Concepts (Distinct from the 6 Core Patterns)
- **Singleton (`campusparking.support.ParkingConfiguration`):** Uses lazy `synchronized getInstance()` initialization to maintain campus-wide runtime settings (`campusName` and `visitorParkingEnabled`), consulted by both `CampusParkingFacade` and `VisitorHourlyPolicy`.
- **Simple Factory (`campusparking.support.SpaceFactory`):** Centralizes `ParkingSpace` construction (`createSpace(id, zone, category)`) using a `switch` expression to resolve default zones per category (`STANDARD -> A`, `PRIORITY -> B`, `VISITOR -> C`, `ACCESSIBLE -> A`) and validate the category.

These two concepts support configuration and object creation cleanly without replacing any of the six required patterns.

---

## 3. Role-to-Class Traceability Table

| Pattern / Concept | Architectural / GoF Role | Concrete Class / Interface | Package |
|---|---|---|---|
| **MVC** | Model (Entities & Services) | `ParkingSpace`, `Driver`, `Vehicle`, `Reservation`, `SpaceCategory`, `DriverCategory`, `CampusParkingFacade`, `DriverRegistry`, `SpaceInventory`, `ConflictValidator` | `campusparking.model`, `campusparking.facade` |
| **MVC** | View | `ParkingConsoleView` | `campusparking.view` |
| **MVC** | Controller | `ParkingController` | `campusparking.controller` |
| **Strategy** | Strategy Interface | `ParkingPolicyStrategy` | `campusparking.strategy` |
| **Strategy** | Concrete Strategies | `StudentPermitPolicy`, `StaffPriorityPolicy`, `VisitorHourlyPolicy`, `AccessiblePermitPolicy` | `campusparking.strategy` |
| **Strategy** | Context | `CampusParkingFacade` (`policyStrategy`, `setPolicyStrategy`) | `campusparking.facade` |
| **Observer** | Subject Interface | `ParkingSubject` | `campusparking.observer` |
| **Observer** | Concrete Subject | `CampusParkingFacade` | `campusparking.facade` |
| **Observer** | Observer Interface | `ParkingObserver` | `campusparking.observer` |
| **Observer** | Concrete Observers | `DriverNotificationObserver`, `OccupancyAuditLogObserver` | `campusparking.observer` |
| **State** *(Breadth #1)* | Context | `Reservation` | `campusparking.model` |
| **State** *(Breadth #1)* | State Interface | `ReservationState` | `campusparking.state` |
| **State** *(Breadth #1)* | Concrete States | `ActiveState`, `CompletedState`, `CancelledState` | `campusparking.state` |
| **Command** *(Breadth #2)* | Command Interface | `ParkingCommand` | `campusparking.command` |
| **Command** *(Breadth #2)* | Concrete Commands | `ReserveSpaceCommand`, `CancelReservationCommand`, `CompleteReservationCommand`, `NoCommand` | `campusparking.command` |
| **Command** *(Breadth #2)* | Invoker | `CommandInvoker` | `campusparking.command` |
| **Facade** | Facade | `CampusParkingFacade` | `campusparking.facade` |
| **Facade** | Subsystem Components | `DriverRegistry`, `SpaceInventory`, `ConflictValidator` | `campusparking.facade` |
| **Singleton** *(Supporting)* | Singleton | `ParkingConfiguration` | `campusparking.support` |
| **Simple Factory** *(Supporting)* | Factory | `SpaceFactory` | `campusparking.support` |

---

## 4. Validation Rules & Error Handling

Invalid operations are never silently ignored; they throw meaningful `IllegalArgumentException` or `IllegalStateException` instances that `CommandInvoker` logs and `ParkingController` displays via `ParkingConsoleView.showError(...)`:

1. **Missing or Duplicate Identifiers:** `DriverRegistry` and `SpaceInventory` reject unknown or duplicate IDs with `IllegalArgumentException`.
2. **Invalid Time Windows:** `ConflictValidator.validateTimeWindow` enforces `0 <= startHour < endHour <= 24`.
3. **Time-Slot Overlap:** `ConflictValidator.validateNoOverlap` rejects any booking on the same `spaceId` where `startHour < existing.endHour && endHour > existing.startHour` for an `ACTIVE` reservation.
4. **Configuration & Policy Violations:** `CampusParkingFacade.reserveSpace` rejects visitor requests when `ParkingConfiguration.isVisitorParkingEnabled()` is `false`, and rejects ineligible `(Driver, ParkingSpace)` pairs under the active `ParkingPolicyStrategy`.
5. **Illegal State Transitions:** `CompletedState` and `CancelledState` throw `IllegalStateException` on any subsequent `complete()` or `cancel()` call.

---

## 5. End-to-End Execution Flow & Demo Instructions

### Runtime Flow for a Reservation Request
1. `Main` or the interactive menu invokes `ParkingController.reserveSpace(...)`.
2. `ParkingController` instantiates `ReserveSpaceCommand` and passes it to `CommandInvoker.executeCommand(...)`.
3. `ReserveSpaceCommand.execute()` calls `CampusParkingFacade.reserveSpace(...)`.
4. `CampusParkingFacade` resolves the `Driver` and `ParkingSpace`, validates the time window and `ParkingConfiguration`, verifies `policyStrategy.isEligible(driver, space)`, checks `ConflictValidator`, computes the fee via `policyStrategy.calculateFee(...)`, instantiates `Reservation` (initially in `ActiveState`, marking the space occupied), and invokes `notifyObservers("CREATED", ...)`.
5. Both `DriverNotificationObserver` and `OccupancyAuditLogObserver` process the event independently.
6. `ParkingController` forwards the resulting `Reservation` (or any thrown exception message) to `ParkingConsoleView`.

### Running the Demonstration
Compile and run `campusparking.Main` via CLI (`javac -d out ...` then `java -cp out campusparking.Main`) or NetBeans (`F6`). The automated 10-step Scenario C demonstration runs immediately, exercises all 6 core patterns, all 4 policies, all 3 invalid test cases, capacity release, and audit summaries, and then opens the interactive console menu (`0` exits cleanly).

---

## 6. Team Contribution Breakdown (Template for 4–5 Students)

| Member | Assigned Modules & Responsibilities | Discussion Readiness |
|---|---|---|
| **Member 1** | `campusparking.model.*`, `ParkingConsoleView`, `ParkingController` | Explains MVC boundaries, domain validation, and exception handling flow |
| **Member 2** | `campusparking.strategy.*` (`ParkingPolicyStrategy` and 4 concrete policies) | Explains runtime strategy swapping, eligibility rules, and fee formulas |
| **Member 3** | `campusparking.state.*` (`ReservationState`, `ActiveState`, `CompletedState`, `CancelledState`) | Explains state transitions, space release, and invalid-transition rejection |
| **Member 4** | `campusparking.command.*` (`ParkingCommand`, 3 commands, `CommandInvoker`) & `CampusParkingFacade` | Explains command encapsulation, history logging, and facade subsystem coordination |
| **Member 5** | `campusparking.observer.*`, `campusparking.support.*`, `Main.java`, `uml/class_diagram.puml`, `DESIGN_REPORT.md` | Explains observer event decoupling, Singleton/Factory justification, and end-to-end demo |
