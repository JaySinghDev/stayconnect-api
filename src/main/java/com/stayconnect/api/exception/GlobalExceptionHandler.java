package com.stayconnect.api.exception;

import com.stayconnect.api.dto.response.ApiResponse;
import java.util.Map;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Translates exceptions into the standard {@link ApiResponse} format. */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiResponse<Void>> handleNotFound(ResourceNotFoundException ex) {
        LOGGER.warn("Not found: {}", ex.getMessage());
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(DuplicateResourceException.class)
    ResponseEntity<ApiResponse<Void>> handleDuplicate(DuplicateResourceException ex) {
        LOGGER.warn("Duplicate: {}", ex.getMessage());
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiResponse<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
        LOGGER.warn("Data integrity violation", ex);
        return error(HttpStatus.CONFLICT, "The request conflicts with existing data");
    }

    /** Raised when a client sorts by a field that does not exist. */
    @ExceptionHandler(PropertyReferenceException.class)
    ResponseEntity<ApiResponse<Void>> handleUnknownProperty(PropertyReferenceException ex) {
        LOGGER.warn("Request used an unknown sort property");
        return error(HttpStatus.BAD_REQUEST,
                "Unknown property: " + ex.getPropertyName());
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex) {
        LOGGER.warn("Access denied: {}", ex.getMessage());
        return error(HttpStatus.FORBIDDEN, "You do not have permission to access this resource");
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException ex) {
        LOGGER.warn("Login failed: {}", ex.getClass().getSimpleName());
        return error(HttpStatus.UNAUTHORIZED, "Invalid username or password");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new TreeMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        LOGGER.warn("Validation failed for fields: {}", errors.keySet());
        return handleExceptionInternal(
                ex, ApiResponse.error(status, "Validation failed", errors), headers, status, request);
    }

    /** Anything not handled above; details go to the log, not the client. */
    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex) {
        LOGGER.error("Unexpected error", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again later");
    }

    /** Puts Spring MVC's own errors, such as malformed JSON, into the standard format. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (!(body instanceof ApiResponse<?>)) {
            LOGGER.warn("Request failed: status={}, cause={}", status.value(), ex.getClass().getSimpleName());
            ProblemDetail problem = body instanceof ProblemDetail detail ? detail
                    : ex instanceof ErrorResponse errorResponse ? errorResponse.getBody() : null;
            String message = problem != null && problem.getDetail() != null
                    ? problem.getDetail() : "The request could not be processed";
            body = ApiResponse.error(status, message);
        }
        return super.handleExceptionInternal(ex, body, headers, status, request);
    }

    private static ResponseEntity<ApiResponse<Void>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(ApiResponse.error(status, message));
    }
}
