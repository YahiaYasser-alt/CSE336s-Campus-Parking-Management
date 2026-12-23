package campusparking.facade;

import campusparking.model.Reservation;

import java.util.List;

public class ConflictValidator {
    public void validateTimeWindow(int startHour, int endHour) {
        if (startHour < 0 || endHour > 24 || startHour >= endHour) {
            throw new IllegalArgumentException(
                    "Invalid time slot: " + startHour + ":00-" + endHour + ":00");
        }
    }

    public void validateNoOverlap(String spaceId, int startHour, int endHour, List<Reservation> existingReservations) {
        for (Reservation existing : existingReservations) {
            if (!existing.isActive()) {
                continue;
            }
            if (!existing.getSpace().getSpaceId().equals(spaceId)) {
                continue;
            }
            if (startHour < existing.getEndHour() && endHour > existing.getStartHour()) {
                throw new IllegalStateException(
                        "Space " + spaceId + " is already booked from "
                                + existing.getStartHour() + ":00 to " + existing.getEndHour() + ":00");
            }
        }
    }
}
