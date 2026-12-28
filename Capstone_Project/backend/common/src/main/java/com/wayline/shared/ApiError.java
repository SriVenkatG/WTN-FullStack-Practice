package com.wayline.shared;

import org.springframework.http.HttpStatus;

public class ApiError extends RuntimeException {
    private final HttpStatus status;
    public ApiError(HttpStatus status, String message) { super(message); this.status = status; }
    public HttpStatus status() { return status; }
    public static ApiError bad(String message) { return new ApiError(HttpStatus.BAD_REQUEST, message); }
    public static ApiError missing(String message) { return new ApiError(HttpStatus.NOT_FOUND, message); }
    public static ApiError conflict(String message) { return new ApiError(HttpStatus.CONFLICT, message); }
    public static ApiError forbidden(String message) { return new ApiError(HttpStatus.FORBIDDEN, message); }
    public static ApiError unavailable(String message) { return new ApiError(HttpStatus.SERVICE_UNAVAILABLE, message); }
}
