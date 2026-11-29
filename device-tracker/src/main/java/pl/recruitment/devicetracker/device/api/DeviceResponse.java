package pl.recruitment.devicetracker.device.api;

import pl.recruitment.devicetracker.device.Device;
import pl.recruitment.devicetracker.device.DeviceType;

import java.time.Instant;

public record DeviceResponse(String identifier, String name, DeviceType type, Instant registeredAt) {

    static DeviceResponse from(Device device) {
        return new DeviceResponse(device.identifier(), device.name(), device.type(), device.registeredAt());
    }
}
