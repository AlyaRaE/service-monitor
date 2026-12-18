package ru.servicemonitor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "health_checks")
public class HealthCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "app_id", nullable = false)
    private MonitoredApp app;

    @Column(nullable = false)
    private String status;

    private String reason;

    @Column(name = "response_time_ms")
    private Long responseTimeMs;

    @Column(name = "checked_at", nullable = false)
    private LocalDateTime checkedAt;

    @Column(name = "error_reason")
    private String errorReason;

    public HealthCheck() {
    }

    @PrePersist

    public void prePersist() {
        checkedAt = LocalDateTime.now();
    }

    public String getErrorReason() { return errorReason; }

    public void setErrorReason(String errorReason) { this.errorReason = errorReason; }

    public Long getId() {
        return id;
    }

    public MonitoredApp getApp() {
        return app;
    }

    public void setApp(MonitoredApp app) {
        this.app = app;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Long getResponseTimeMs() {
        return responseTimeMs;
    }

    public void setResponseTimeMs(Long responseTimeMs) {
        this.responseTimeMs = responseTimeMs;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }

}
