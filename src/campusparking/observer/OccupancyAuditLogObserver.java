package campusparking.observer;

import campusparking.model.Reservation;

import java.util.ArrayList;
import java.util.List;

public class OccupancyAuditLogObserver implements ParkingObserver {
    private final List<String> auditLog = new ArrayList<>();

    @Override
    public void onReservationEvent(String eventType, Reservation reservation, int availableSpaces, int totalSpaces) {
        int occupiedSpaces = totalSpaces - availableSpaces;
        int occupancyPercent = totalSpaces == 0 ? 0 : (occupiedSpaces * 100) / totalSpaces;
        String entry = eventType
                + " | " + reservation.getReservationId()
                + " | Space: " + reservation.getSpace().getSpaceId()
                + " | Status: " + reservation.getStatusName()
                + " | Available: " + availableSpaces + "/" + totalSpaces
                + " (" + occupancyPercent + "% occupied)";
        auditLog.add(entry);
        System.out.println("[Occupancy Audit] " + entry);
    }

    public List<String> getAuditLog() {
        return new ArrayList<>(auditLog);
    }
}
