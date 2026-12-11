package com.jubhub.model.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record JobDeadlineRequest(@NotNull @Future Instant deadline) {
}
