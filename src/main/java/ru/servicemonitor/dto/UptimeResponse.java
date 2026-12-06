package ru.servicemonitor.dto;

public record UptimeResponse(
        Long appId,
        String appName,
        long totalChecks,
        long upChecks,
        double uptimePercent
) {
}