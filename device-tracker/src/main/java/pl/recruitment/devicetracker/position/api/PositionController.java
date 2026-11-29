package pl.recruitment.devicetracker.position.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.recruitment.devicetracker.position.PositionService;

@RestController
@RequestMapping("/api/devices/{identifier}/positions")
class PositionController {

    private final PositionService positionService;

    PositionController(PositionService positionService) {
        this.positionService = positionService;
    }

    /**
     * 202 Accepted zamiast 201: kontrakt od początku zakłada przetwarzanie asynchroniczne
     * (kolejka), więc przejście na nie nie zmieni API dla urządzeń.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    void report(@PathVariable String identifier, @Valid @RequestBody ReportPositionRequest request) {
        positionService.report(identifier, request.latitude(), request.longitude(), request.recordedAt());
    }

    @GetMapping("/latest")
    PositionResponse latest(@PathVariable String identifier) {
        return PositionResponse.from(positionService.lastPosition(identifier));
    }
}
