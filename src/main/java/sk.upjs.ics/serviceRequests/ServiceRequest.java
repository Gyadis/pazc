package sk.upjs.ics.serviceRequests;

import sk.upjs.ics.devices.Device;
import sk.upjs.ics.users.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ServiceRequest(
        Long id,
        User customer,
        User employee,
        Device device,
        String title,
        String problemDescription,
        String diagnosis,
        Status status,
        Priority priority,
        LocalDateTime createdAt,
        LocalDateTime  completedAt,
        BigDecimal price
) {
    public enum Status {
        RECEIVED,
        DIAGNOSIS,
        WAITING_FOR_PARTS,
        IN_PROGRESS,
        COMPLETED,
        READY_FOR_PICKUP,
        DELIVERED,
        CANCELLED
    }
    public enum Priority {
        LOW,
        NORMAL,
        HIGH,
        URGENT
    }
}
