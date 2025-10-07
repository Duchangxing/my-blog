package com.myblog.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApiError {
    private int status;
    private String message;
    private String path;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;
    private String error;
    private String trace;

    public ApiError() {
        timestamp = LocalDateTime.now();
    }

    public ApiError(int status, String message, String path) {
        this();
        this.status = status;
        this.message = message;
        this.path = path;
    }

    public ApiError(int status, String message, String path, String error) {
        this(status, message, path);
        this.error = error;
    }
}