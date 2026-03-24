package com.sakshi.aijobmatcher.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when resume text extraction or parsing fails (e.g. Tika or IO errors).
 * Automatically maps to HTTP 500 Internal Server Error.
 */
@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class ResumeProcessingException extends RuntimeException {

    public ResumeProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
