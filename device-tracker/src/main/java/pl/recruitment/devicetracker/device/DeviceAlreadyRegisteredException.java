package pl.recruitment.devicetracker.device;

public class DeviceAlreadyRegisteredException extends RuntimeException {

    public DeviceAlreadyRegisteredException(String identifier) {
        super("Device '%s' is already registered".formatted(identifier));
    }
}
