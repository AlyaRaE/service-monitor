package ru.servicemonitor.service;

import ru.servicemonitor.dto.UptimeResponse;
import ru.servicemonitor.dto.DowntimeResponse;
import ru.servicemonitor.entity.HealthCheck;
import ru.servicemonitor.entity.MonitoredApp;
import ru.servicemonitor.repository.HealthCheckRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class StatsService {

    private final HealthCheckRepository checkRepository;
    private final AppService appService;

    public StatsService(
            HealthCheckRepository checkRepository,
            AppService appService) {

        this.checkRepository = checkRepository;
        this.appService = appService;
    }

    private List<HealthCheck> getChecks(
            Long appId,
            LocalDateTime from,
            LocalDateTime to) {

        return checkRepository
                .findByAppIdAndCheckedAtBetweenOrderByCheckedAtAsc(
                        appId, from, to
                );
    }

    public UptimeResponse getUptime(
            Long appId,
            LocalDateTime from,
            LocalDateTime to) {

        MonitoredApp app = appService.getAppById(appId);

        List<HealthCheck> checks =
                getChecks(appId, from, to);

        long total = checks.size();

        long up = checks.stream()
                .filter(c -> "UP".equals(c.getStatus()))
                .count();

        double percent = total == 0
                ? 0
                : Math.round(up * 10000.0 / total) / 100.0;

        return new UptimeResponse(
                appId,
                app.getName(),
                total,
                up,
                percent
        );
    }

    public DowntimeResponse getDowntimes(
            Long appId,
            LocalDateTime from,
            LocalDateTime to) {

        appService.getAppById(appId);

        List<HealthCheck> checks =
                getChecks(appId, from, to);

        List<DowntimeResponse.DowntimeInterval> intervals =
                new ArrayList<>();

        LocalDateTime downtimeStart = null;

        for (HealthCheck check : checks) {

            if ("DOWN".equals(check.getStatus())
                    && downtimeStart == null) {

                downtimeStart = check.getCheckedAt();

            } else if ("UP".equals(check.getStatus())
                    && downtimeStart != null) {

                intervals.add(
                        new DowntimeResponse.DowntimeInterval(
                                downtimeStart,
                                check.getCheckedAt()
                        )
                );

                downtimeStart = null;
            }
        }

        if (downtimeStart != null) {
            intervals.add(
                    new DowntimeResponse.DowntimeInterval(
                            downtimeStart,
                            to
                    )
            );
        }

        return new DowntimeResponse(appId, intervals);
    }
}
