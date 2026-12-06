package ru.servicemonitor.repository;

import ru.servicemonitor.entity.HealthCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

import java.util.List;

public interface HealthCheckRepository
        extends JpaRepository<HealthCheck, Long> {

    List<HealthCheck> findByAppIdOrderByCheckedAtDesc(Long appId);
    List<HealthCheck> findByAppIdAndCheckedAtBetweenOrderByCheckedAtAsc(
            Long appId,
            LocalDateTime from,
            LocalDateTime to
    );
}
