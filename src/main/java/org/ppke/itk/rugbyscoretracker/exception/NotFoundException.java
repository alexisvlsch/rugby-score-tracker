package org.ppke.itk.rugbyscoretracker.exception;

/** Thrown when an id does not exist in the database. Turned into 404 by GlobalExceptionHandler. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
