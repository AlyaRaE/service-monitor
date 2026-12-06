package ru.servicemonitor.service;

import ru.servicemonitor.entity.MonitoredApp;
import ru.servicemonitor.repository.MonitoredAppRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppService {

    private final MonitoredAppRepository repository;

    public AppService(MonitoredAppRepository repository) {
        this.repository = repository;
    }

    public MonitoredApp addApp(String name, String url) {

        MonitoredApp app = new MonitoredApp();

        app.setName(name);
        app.setUrl(url);
        app.setEnabled(true);

        return repository.save(app);
    }

    public List<MonitoredApp> getAllApps() {
        return repository.findAll();
    }

    public MonitoredApp getAppById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("App not found"));
    }
}
