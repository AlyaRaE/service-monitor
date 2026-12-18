package ru.servicemonitor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.servicemonitor.entity.HealthCheck;
import ru.servicemonitor.entity.MonitoredApp;
import ru.servicemonitor.repository.HealthCheckRepository;
import ru.servicemonitor.repository.MonitoredAppRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.List;

@Service
public class MonitoringService {

    private final MonitoredAppRepository appRepository;
    private final HealthCheckRepository checkRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    public MonitoringService(
            MonitoredAppRepository appRepository,
            HealthCheckRepository checkRepository) {

        this.appRepository = appRepository;
        this.checkRepository = checkRepository;
    }

    public void checkAllApps() {

        List<MonitoredApp> apps =
                appRepository.findByEnabledTrue();

        for (MonitoredApp app : apps) {
            checkApp(app);
        }
    }

    public void checkApp(MonitoredApp app) {

        long startTime = System.currentTimeMillis();

        String status = "DOWN";
        String reason = "UNKNOWN_ERROR";
        Long responseTime = null;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(app.getUrl()))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            responseTime = System.currentTimeMillis() - startTime;

            if (response.statusCode() < 200 ||
                    response.statusCode() >= 300) {

                reason = "HTTP_ERROR";

            } else {

                JsonNode json = objectMapper.readTree(response.body());

                if (!json.has("status") ||
                        !json.get("status").isTextual()) {

                    reason = "INVALID_RESPONSE";

                } else {

                    String result = json.get("status").asText();

                    if ("UP".equalsIgnoreCase(result)) {
                        status = "UP";
                        reason = "OK";
                    } else if ("DOWN".equalsIgnoreCase(result)) {
                        reason = "SERVICE_DOWN";
                    } else {
                        reason = "INVALID_STATUS";
                    }
                }
            }


        } catch (HttpTimeoutException e) {
            reason = "TIMEOUT";

        } catch (IllegalArgumentException e) {
            reason = "INVALID_URL";

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            reason = "INTERRUPTED";

        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            reason = "INVALID_RESPONSE";

        } catch (IOException e) {
            reason = "CONNECTION_ERROR";

        } catch (Exception e) {
            reason = "UNKNOWN_ERROR";
        }

        HealthCheck check = new HealthCheck();

        check.setApp(app);
        check.setStatus(status);
        check.setReason(reason);
        check.setErrorReason(status.equals("DOWN") ? reason : null);
        check.setResponseTimeMs(responseTime);

        checkRepository.save(check);

        System.out.println(
                "App: " + app.getName() +
                        " | Status: " + status +
                        " | Reason: " + reason
        );
    }
}
