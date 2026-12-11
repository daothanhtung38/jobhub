package com.jubhub.model.dto.request;

import jakarta.validation.constraints.NotNull;

public record JobLifecycleRequest(@NotNull Action action) {
    public enum Action {
        SUBMIT, PAUSE, RESUME, CLOSE
    }
}
