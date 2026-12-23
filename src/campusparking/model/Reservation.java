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
        this.reservationId = reservationId;
        this.driver = driver;
        this.space = space;
        this.startHour = startHour;
        this.endHour = endHour;
        this.fee = fee;
        this.policyName = policyName;
        this.state = new ActiveState(this);
        this.space.markOccupied();
    }

    public void complete() {
        state.complete();
    }

    public void cancel() {
        state.cancel();
    }

    public void setState(ReservationState state) {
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
        return reservationId + " | " + driver.getName() + " (" + driver.getDriverId() + ")"
                + " | Space: " + space.getSpaceId()
                + " | " + startHour + ":00-" + endHour + ":00"
                + " | Fee: $" + fee
                + " | " + policyName
                + " | " + getStatusName();
    }
}
