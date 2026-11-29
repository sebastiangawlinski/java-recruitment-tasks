package pl.recruitment.devicetracker.device.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.recruitment.devicetracker.common.SliceResponse;
import pl.recruitment.devicetracker.device.Device;
import pl.recruitment.devicetracker.device.DeviceService;

import java.net.URI;

@RestController
@RequestMapping("/api/devices")
class DeviceController {

    private final DeviceService deviceService;

    DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @PostMapping
    ResponseEntity<DeviceResponse> register(@Valid @RequestBody RegisterDeviceRequest request) {
        Device device = deviceService.register(request.identifier(), request.name(), request.type());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{identifier}")
                .buildAndExpand(device.identifier())
                .toUri();
        return ResponseEntity.created(location).body(DeviceResponse.from(device));
    }

    @GetMapping
    SliceResponse<DeviceResponse> list(@RequestParam(defaultValue = "0") @Min(0) int page,
                                       @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return SliceResponse.from(deviceService.list(page, size), DeviceResponse::from);
    }

    @GetMapping("/{identifier}")
    DeviceResponse get(@PathVariable String identifier) {
        return DeviceResponse.from(deviceService.get(identifier));
    }
}
