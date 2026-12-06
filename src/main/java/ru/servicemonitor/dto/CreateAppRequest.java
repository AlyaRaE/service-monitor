package ru.servicemonitor.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateAppRequest(

        @NotBlank
        String name,

        @NotBlank
        String url

) {
}