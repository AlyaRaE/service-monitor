package ru.servicemonitor.controller;

import ru.servicemonitor.dto.CreateAppRequest;
import ru.servicemonitor.dto.StatusResponse;
import ru.servicemonitor.entity.HealthCheck;
import ru.servicemonitor.entity.MonitoredApp;
import ru.servicemonitor.repository.HealthCheckRepository;
import ru.servicemonitor.service.AppService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Validated
public class AppController {

    private final AppService appService;
    private final HealthCheckRepository checkRepository;

    public AppController(
            AppService appService,
            HealthCheckRepository checkRepository) {

        this.appService = appService;
        this.checkRepository = checkRepository;
    }

    @PostMapping("/admin/apps")
    @ResponseStatus(HttpStatus.CREATED)
    public MonitoredApp addApp(
            @Valid @RequestBody CreateAppRequest request) {

        return appService.addApp(
                request.name(),
                request.url()
        );
    }

    @GetMapping("/apps")
    public List<MonitoredApp> getApps() {
        return appService.getAllApps();
    }

    @GetMapping("/apps/{id}/status")
    public StatusResponse getStatus(@PathVariable Long id) {

        appService.getAppById(id);

        List<HealthCheck> checks =
                checkRepository.findByAppIdOrderByCheckedAtDesc(id);

        if (checks.isEmpty()) {
            return new StatusResponse("UNKNOWN");
        }

        return new StatusResponse(
                checks.get(0).getStatus()
        );
    }
}
