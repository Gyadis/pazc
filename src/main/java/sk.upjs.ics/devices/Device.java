package sk.upjs.ics.devices;

import sk.upjs.ics.users.User;

public record Device(
        Long id,
        User user,
        DeviceType deviceType,
        String manufacturer,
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

    @Override
    public String toString() {
        return manufacturer + " " + model + (serialNumber != null ? " [" + serialNumber + "]" : "");
    }

}
