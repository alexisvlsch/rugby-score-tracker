package org.ppke.itk.rugbyscoretracker.exception;

import java.time.LocalDateTime;

/** Uniform JSON body for every error returned by the API. */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path) {
}
