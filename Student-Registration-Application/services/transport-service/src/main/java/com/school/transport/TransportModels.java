package com.school.transport;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;

public final class TransportModels {
    private TransportModels() {
    }

    public record RouteStop(
            String stopId,
            String vehicleId,
            String name,
            int seatCapacity) {
    }

    public record PickupRequest(
            @NotBlank String homeAddress,
            @NotBlank String stopId,
            @NotNull LocalDate effectiveFrom) {
    }

    public record PickupResponse(
            String studentId,
            String homeAddress,
            String stopId,
            String vehicleId,
            LocalDate effectiveFrom,
            String status,
            Instant updatedAt) {
    }
}
