package sk.upjs.ics.devices;

public record Device(
        Long id,
        Long userId,
        DeviceType deviceType,
        String manufacture,
        String model,
        String serialNumber,
        String description
) {
    public enum DeviceType {
        LAPTOP,
        DESKTOP,
        MONITOR,
        PRINTER,
        TABLET,
        SMARTPHONE,
        OTHER
    }
}
