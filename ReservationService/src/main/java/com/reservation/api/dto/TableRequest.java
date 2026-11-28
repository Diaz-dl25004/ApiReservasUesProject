package com.reservation.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TableRequest(
        @NotNull @Min(1) Integer number,
        @NotNull @Min(1) Integer capacity) {
}
