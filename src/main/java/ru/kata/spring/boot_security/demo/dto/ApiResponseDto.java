package ru.kata.spring.boot_security.demo.dto;

public class ApiResponseDto {
    private final String status;
    private final String message;

    public ApiResponseDto(String status, String message) {
        this.status = status;
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
