package com.school.transport;

import com.school.common.ApiException;
import com.school.transport.TransportModels.PickupRequest;
import com.school.transport.TransportModels.PickupResponse;
import com.school.transport.TransportModels.RouteStop;
import java.time.LocalDate;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class TransportService {
    private final Map<String, RouteStop> stops = new ConcurrentHashMap<>();
    private final Map<String, PickupResponse> assignments = new ConcurrentHashMap<>();

    public TransportService() {
        stops.put("STOP-001", new RouteStop("STOP-001", "VEHICLE-001", "North Gate", 40));
        stops.put("STOP-002", new RouteStop("STOP-002", "VEHICLE-001", "Library Corner", 40));
        stops.put("STOP-003", new RouteStop("STOP-003", "VEHICLE-002", "East Park", 32));
    }

    public List<RouteStop> listStops() {
        return stops.values().stream().sorted((left, right) -> left.stopId().compareTo(right.stopId())).toList();
    }

    public synchronized PickupResponse updatePickup(String studentId, PickupRequest request) {
        if (request.effectiveFrom().isBefore(LocalDate.now())) {
            throw ApiException.badRequest("effectiveFrom cannot be in the past");
        }
        RouteStop stop = stops.get(request.stopId());
        if (stop == null) {
            throw ApiException.notFound("Route stop was not found");
        }

        long occupancy = assignments.values().stream()
                .filter(item -> item.vehicleId().equals(stop.vehicleId()))
                .filter(item -> !item.studentId().equals(studentId))
                .filter(item -> !item.status().equals("CANCELLED"))
                .count();
        if (occupancy >= stop.seatCapacity()) {
            throw ApiException.conflict("Vehicle has no available seats");
        }

        String status = request.effectiveFrom().isAfter(LocalDate.now()) ? "SCHEDULED" : "ACTIVE";
        PickupResponse response = new PickupResponse(
                studentId,
                request.homeAddress(),
                stop.stopId(),
                stop.vehicleId(),
                request.effectiveFrom(),
                status,
                Instant.now());
        assignments.put(studentId, response);
        return response;
    }

    public PickupResponse getPickup(String studentId) {
        PickupResponse response = assignments.get(studentId);
        if (response == null) {
            throw ApiException.notFound("Pickup assignment was not found");
        }
        return response;
    }
}
