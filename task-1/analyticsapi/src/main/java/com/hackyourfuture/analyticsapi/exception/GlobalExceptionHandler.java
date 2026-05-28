package com.hackyourfuture.analyticsapi.exception;


import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.HashMap;
import java.util.Map;
import com.hackyourfuture.analyticsapi.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles {@link AnalyticsRecordNotFoundException} by producing a 404 Not Found
     * error response that includes the exception message and the originating request path.
     *
     * @param ex      the exception thrown when an analytics record could not be located
     * @param request the current HTTP request, used to extract the request URI
     * @return an {@link ErrorResponse} describing the not-found condition
     */
    @ExceptionHandler(AnalyticsRecordNotFoundException.class)
    public ErrorResponse handleAnalyticsRecordNotFoundException(
            AnalyticsRecordNotFoundException ex,
            HttpServletRequest request
    ) {

        return ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .build();
    }

    /**
     * Handles bean-validation failures raised on {@code @Valid} request bodies and
     * returns a 400 Bad Request payload containing a per-field error map.
     *
     * @param ex the validation exception holding the field-level binding errors
     * @return a map with the HTTP status, an overall message, and a field-keyed error map
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, Object> handleValidationException(
            MethodArgumentNotValidException ex
    ) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors.put(
                        error.getField(),
                        error.getDefaultMessage()
                ));

        Map<String, Object> response = new HashMap<>();
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("message", "Validation failed");
        response.put("errors", errors);

        return response;
    }

    /**
     * Handles {@link InvalidDateRangeException} by producing a 400 Bad Request
     * error response that includes the exception message and the originating request path.
     *
     * @param ex      the exception thrown when a filter receives a malformed date range
     * @param request the current HTTP request, used to extract the request URI
     * @return an {@link ErrorResponse} describing the invalid-date-range condition
     */
    @ExceptionHandler(InvalidDateRangeException.class)
    public ErrorResponse handleInvalidDateRangeException(
            InvalidDateRangeException ex,
            HttpServletRequest request
    ) {

        return ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .build();
    }
}