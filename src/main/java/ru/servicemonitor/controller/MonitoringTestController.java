package ru.servicemonitor.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class MonitoringTestController {

    // Тест 1: приложение сообщает, что оно работает
    @GetMapping("/test/health-up")
    public Map<String, String> healthUp() {
        return Map.of("status", "UP");
    }

    // Тест 2: приложение сообщает, что оно недоступно
    @GetMapping("/test/health-down")
    public Map<String, String> healthDown() {
        return Map.of("status", "DOWN");
    }

    // Тест 3: приложение возвращает неправильный JSON
    @GetMapping(
            value = "/test/invalid-json",
            produces = MediaType.TEXT_PLAIN_VALUE
    )
    public String invalidJson() {
        return "This is not a JSON response";
    }

    // Тест 4: приложение отвечает слишком долго
    @GetMapping("/test/timeout")
    public Map<String, String> timeout() throws InterruptedException {

        Thread.sleep(7000);

        return Map.of("status", "UP");
    }
}
