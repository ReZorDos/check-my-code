package com.technokratos.agona.events.model;

import lombok.Builder;

import java.util.UUID;

@Builder
public record ReviewNotAvailableEvent(UUID taskId) {
}
