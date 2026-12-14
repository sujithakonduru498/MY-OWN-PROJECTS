package com.school.transport;

import com.school.transport.TransportModels.PickupRequest;
import com.school.transport.TransportModels.PickupResponse;
import com.school.transport.TransportModels.RouteStop;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transport")
public class TransportController {
    private final TransportService transportService;

    public TransportController(TransportService transportService) {
        this.transportService = transportService;
    }

    @GetMapping("/stops")
    public List<RouteStop> stops() {
        return transportService.listStops();
    }

    @PutMapping("/students/{studentId}/pickup")
    public PickupResponse updatePickup(
            @PathVariable String studentId,
            @Valid @RequestBody PickupRequest request) {
        return transportService.updatePickup(studentId, request);
    }

    @GetMapping("/students/{studentId}/pickup")
    public PickupResponse getPickup(@PathVariable String studentId) {
        return transportService.getPickup(studentId);
    }
}
