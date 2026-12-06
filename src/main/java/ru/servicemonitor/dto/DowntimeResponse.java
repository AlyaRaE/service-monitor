package ru.servicemonitor.dto;

import java.time.LocalDateTime;
import java.util.List;

public record DowntimeResponse(
        Long appId,
        List<DowntimeInterval> downtimes
) {
    public record DowntimeInterval(
            LocalDateTime from,
            LocalDateTime to
    ) {
    }
}