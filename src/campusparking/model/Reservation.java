package campusparking.model;

import campusparking.state.ActiveState;
import campusparking.state.ReservationState;

public class Reservation {
    private final String reservationId;
    private final Driver driver;
    private final ParkingSpace space;
    private final int startHour;
    private final int endHour;
    private final double fee;
    private final String policyName;
    private ReservationState state;

    public Reservation(String reservationId, Driver driver, ParkingSpace space,
                       int startHour, int endHour, double fee, String policyName) {
        if (reservationId == null || reservationId.isBlank()) {
            throw new IllegalArgumentException("Reservation ID cannot be empty.");
        }
        if (driver == null || space == null) {
            throw new IllegalArgumentException("Driver and parking space are required.");
        }
        if (startHour < 0 || endHour > 24 || startHour >= endHour) {
            throw new IllegalArgumentException("Invalid time window: startHour must be < endHour within 0..24.");
        }
        this.reservationId = reservationId;
        this.driver = driver;
        this.space = space;
        this.startHour = startHour;
        this.endHour = endHour;
        this.fee = fee;
        this.policyName = policyName;
        this.state = new ActiveState();
        this.space.markOccupied();
    }

    public void complete() {
        state.complete(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    public void setState(ReservationState state) {
        if (state == null) {
            throw new IllegalArgumentException("Reservation state cannot be null.");
        }
        this.state = state;
    }

    public ReservationState getState() {
        return state;
    }

    public String getStatusName() {
        return state.getStatusName();
    }

    public boolean isActive() {
        return "ACTIVE".equals(state.getStatusName());
    }

    public String getReservationId() {
        return reservationId;
    }

    public Driver getDriver() {
        return driver;
    }

    public ParkingSpace getSpace() {
        return space;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getEndHour() {
        return endHour;
    }

    public int getDurationHours() {
        return endHour - startHour;
    }

    public double getFee() {
        return fee;
    }

    public String getPolicyName() {
        return policyName;
    }

    @Override
    public String toString() {
        return String.format("%s | Driver: %s (%s) | Space: %s | %02d:00-%02d:00 | Fee: $%.2f | Policy: %s | Status: %s",
                reservationId, driver.getName(), driver.getDriverId(), space.getSpaceId(),
                startHour, endHour, fee, policyName, getStatusName());
    }
}
