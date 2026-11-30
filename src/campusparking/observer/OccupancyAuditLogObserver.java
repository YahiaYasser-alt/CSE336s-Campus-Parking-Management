package campusparking.observer;

import campusparking.model.Reservation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OccupancyAuditLogObserver implements ParkingObserver {
    private final List<String> auditLog = new ArrayList<>();

    @Override
    public void onReservationEvent(String eventType, Reservation reservation, int availableSpaces, int totalSpaces) {
        int occupiedSpaces = totalSpaces - availableSpaces;
        double occupancyPercent = totalSpaces == 0 ? 0.0 : (occupiedSpaces * 100.0) / totalSpaces;
        String entry = String.format(
                "Event=%-9s | Res=%s | Space=%s | Status=%-9s | Available=%d/%d (%.1f%% occupied)",
                eventType,
                reservation.getReservationId(),
                reservation.getSpace().getSpaceId(),
                reservation.getStatusName(),
                availableSpaces,
                totalSpaces,
                occupancyPercent);
        auditLog.add(entry);
        System.out.println("  [Occupancy Audit]     " + entry);
    }

    public List<String> getAuditLog() {
        return Collections.unmodifiableList(auditLog);
    }
}
