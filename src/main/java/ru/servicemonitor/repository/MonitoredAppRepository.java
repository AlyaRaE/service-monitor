package ru.servicemonitor.repository;

import ru.servicemonitor.entity.MonitoredApp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MonitoredAppRepository
        extends JpaRepository<MonitoredApp, Long> {

    List<MonitoredApp> findByEnabledTrue();

}
