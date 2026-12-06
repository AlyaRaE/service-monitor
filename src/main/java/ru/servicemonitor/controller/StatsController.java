package ru.servicemonitor.controller;

import ru.servicemonitor.dto.UptimeResponse;
import ru.servicemonitor.dto.DowntimeResponse;
import ru.servicemonitor.service.StatsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/uptime")
    public UptimeResponse getUptime(

            @RequestParam Long appId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to) {

        return statsService.getUptime(appId, from, to);
    }

    @GetMapping("/downtimes")
    public DowntimeResponse getDowntimes(

            @RequestParam Long appId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to) {

        return statsService.getDowntimes(appId, from, to);
    }
}
