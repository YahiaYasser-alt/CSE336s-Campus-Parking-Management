package campusparking.facade;

import campusparking.model.Reservation;

import java.util.Collection;

public class ConflictValidator {
    public void validateTimeWindow(int startHour, int endHour) {
        if (startHour < 0 || endHour > 24 || startHour >= endHour) {
            throw new IllegalArgumentException(
                    String.format("Invalid reservation hours (%02d:00-%02d:00): startHour must be less than endHour within 0..24.",
                            startHour, endHour));
        }
    }

    public void validateNoOverlap(String spaceId, int startHour, int endHour, Collection<Reservation> existingReservations) {
        for (Reservation existing : existingReservations) {
            if (!existing.isActive()) {
                continue;
            }
            if (!existing.getSpace().getSpaceId().equals(spaceId)) {
                continue;
            }
            if (startHour < existing.getEndHour() && endHour > existing.getStartHour()) {
                throw new IllegalStateException(
                        String.format("Time-slot conflict on space %s: %02d:00-%02d:00 overlaps active reservation %s (%02d:00-%02d:00).",
                                spaceId, startHour, endHour, existing.getReservationId(),
                                existing.getStartHour(), existing.getEndHour()));
            }
        }
    }
}
