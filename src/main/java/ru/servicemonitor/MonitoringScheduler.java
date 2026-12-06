package ru.servicemonitor;

import ru.servicemonitor.service.MonitoringService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MonitoringScheduler {

    private final MonitoringService monitoringService;

    public MonitoringScheduler(
            MonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @Scheduled(fixedDelay = 60000)
    public void runMonitoring() {
        monitoringService.checkAllApps();
    }
}
