package com.stayconnect.api.dto.response;

import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

/**
 * The body of every API response.
 *
 * @param status the HTTP status code, repeated from the response line
 * @param data the result; null on errors and deletes
 * @param errors validation messages by field name; null unless validation failed
 */
public record ApiResponse<T>(
        boolean success,
        int status,
        String message,
        T data,
        Map<String, String> errors,
        Instant timestamp) {

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, HttpStatus.OK.value(), message, data, null, Instant.now());
    }

    public static <T> ApiResponse<T> created(String message, T data) {
        return new ApiResponse<>(true, HttpStatus.CREATED.value(), message, data, null, Instant.now());
    }

    public static ApiResponse<Void> error(HttpStatusCode status, String message) {
        return error(status, message, null);
    }

    public static ApiResponse<Void> error(HttpStatusCode status, String message, Map<String, String> errors) {
        return new ApiResponse<>(false, status.value(), message, null, errors, Instant.now());
    }
}
