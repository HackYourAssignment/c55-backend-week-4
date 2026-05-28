package com.hackyourfuture.analyticsapi.exception;

public class InvalidDateRangeException extends RuntimeException {

    /**
     * Creates a new exception indicating that a supplied date range is invalid
     * (for example, the start time is after the end time).
     *
     * @param message a human-readable description of why the date range is invalid
     */
    public InvalidDateRangeException(String message) {
        super(message);
    }
}
