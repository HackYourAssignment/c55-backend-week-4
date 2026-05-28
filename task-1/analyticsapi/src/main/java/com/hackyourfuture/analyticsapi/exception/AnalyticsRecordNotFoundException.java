package com.hackyourfuture.analyticsapi.exception;



public class AnalyticsRecordNotFoundException extends RuntimeException {

    /**
     * Creates a new exception indicating that an analytics record could not be located.
     *
     * @param message a human-readable description of the missing record (typically including its trace ID)
     */
    public AnalyticsRecordNotFoundException(String message) {
        super(message);
    }
}