package campusparking.facade;

import campusparking.model.Driver;
import campusparking.model.DriverCategory;
import campusparking.model.ParkingSpace;
import campusparking.model.Reservation;
import campusparking.model.SpaceCategory;
import campusparking.observer.ParkingObserver;
import campusparking.observer.ParkingSubject;
import campusparking.strategy.ParkingPolicyStrategy;
import campusparking.strategy.StudentPermitPolicy;
import campusparking.support.ParkingConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CampusParkingFacade implements ParkingSubject {
    private final DriverRegistry driverRegistry;
    private final SpaceInventory spaceInventory;
    private final ConflictValidator conflictValidator;
    private final Map<String, Reservation> reservations;
    private final List<ParkingObserver> observers;
    private ParkingPolicyStrategy policyStrategy;
    private int reservationCounter;

    public CampusParkingFacade() {
        this(new StudentPermitPolicy());
    }

    public CampusParkingFacade(ParkingPolicyStrategy initialPolicy) {
        if (initialPolicy == null) {
            throw new IllegalArgumentException("Initial parking policy cannot be null.");
        }
        this.driverRegistry = new DriverRegistry();
        this.spaceInventory = new SpaceInventory();
        this.conflictValidator = new ConflictValidator();
        this.reservations = new LinkedHashMap<>();
        this.observers = new ArrayList<>();
        this.policyStrategy = initialPolicy;
        this.reservationCounter = 1000;
    }

    public void registerDriver(Driver driver) {
        driverRegistry.register(driver);
    }

    public void addParkingSpace(ParkingSpace space) {
        spaceInventory.addSpace(space);
    }

    public void setPolicyStrategy(ParkingPolicyStrategy policyStrategy) {
        if (policyStrategy == null) {
            throw new IllegalArgumentException("Policy strategy cannot be null.");
        }
        this.policyStrategy = policyStrategy;
    }

    public ParkingPolicyStrategy getPolicyStrategy() {
        return policyStrategy;
    }

    public List<ParkingSpace> getAvailableSpaces() {
        return spaceInventory.getAvailableSpaces();
    }

    public List<ParkingSpace> getAllSpaces() {
        return spaceInventory.getAllSpaces();
    }

    public List<Driver> getAllDrivers() {
        return driverRegistry.getAllDrivers();
    }

    public List<Reservation> getAllReservations() {
        return Collections.unmodifiableList(new ArrayList<>(reservations.values()));
    }

    public Reservation getReservation(String reservationId) {
        if (reservationId == null || reservationId.isBlank()) {
            throw new IllegalArgumentException("Reservation ID cannot be empty.");
        }
        Reservation reservation = reservations.get(reservationId.trim());
        if (reservation == null) {
            throw new IllegalArgumentException("Unknown reservation ID: " + reservationId);
        }
        return reservation;
    }

    public Reservation reserveSpace(String driverId, String spaceId, int startHour, int endHour) {
        Driver driver = driverRegistry.findById(driverId);
        ParkingSpace space = spaceInventory.findById(spaceId);
        conflictValidator.validateTimeWindow(startHour, endHour);

        if ((driver.getCategory() == DriverCategory.VISITOR || space.getCategory() == SpaceCategory.VISITOR)
                && !ParkingConfiguration.getInstance().isVisitorParkingEnabled()) {
            throw new IllegalStateException("Visitor parking is currently disabled in campus configuration.");
        }

        if (!policyStrategy.isEligible(driver, space)) {
            throw new IllegalStateException(
                    String.format("Policy violation [%s]: %s driver %s is not eligible for %s space %s.",
                            policyStrategy.getPolicyName(),
                            driver.getCategory(),
                            driver.getDriverId(),
                            space.getCategory(),
                            space.getSpaceId()));
        }

        conflictValidator.validateNoOverlap(space.getSpaceId(), startHour, endHour, reservations.values());

        int durationHours = endHour - startHour;
        double fee = policyStrategy.calculateFee(driver, space, durationHours);
        String reservationId = "RES-" + (++reservationCounter);

        Reservation reservation = new Reservation(
                reservationId,
                driver,
                space,
                startHour,
                endHour,
                fee,
                policyStrategy.getPolicyName());
        reservations.put(reservationId, reservation);

        notifyObservers(
                "CREATED",
                reservation,
                spaceInventory.countAvailableSpaces(),
                spaceInventory.countTotalSpaces());
        return reservation;
    }

    public Reservation cancelReservation(String reservationId) {
        Reservation reservation = getReservation(reservationId);
        reservation.cancel();
        syncSpaceOccupancy(reservation.getSpace());

        notifyObservers(
                "CANCELLED",
                reservation,
                spaceInventory.countAvailableSpaces(),
                spaceInventory.countTotalSpaces());
        return reservation;
    }

    public Reservation completeReservation(String reservationId) {
        Reservation reservation = getReservation(reservationId);
        reservation.complete();
        syncSpaceOccupancy(reservation.getSpace());

        notifyObservers(
                "COMPLETED",
                reservation,
                spaceInventory.countAvailableSpaces(),
                spaceInventory.countTotalSpaces());
        return reservation;
    }

    private void syncSpaceOccupancy(ParkingSpace space) {
        for (Reservation r : reservations.values()) {
            if (r.isActive() && r.getSpace().getSpaceId().equals(space.getSpaceId())) {
                space.markOccupied();
                return;
            }
        }
        space.markAvailable();
    }

    @Override
    public void registerObserver(ParkingObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(ParkingObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String eventType, Reservation reservation, int availableSpaces, int totalSpaces) {
        for (ParkingObserver observer : observers) {
            observer.onReservationEvent(eventType, reservation, availableSpaces, totalSpaces);
        }
    }
}
