package pl.recruitment.devicetracker.device;

public class DeviceNotFoundException extends RuntimeException {

    public DeviceNotFoundException(String identifier) {
        super("Device '%s' is not registered".formatted(identifier));
    }
}
