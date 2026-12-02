package org.ppke.itk.rugbyscoretracker.exception;

/** Thrown when the request clashes with existing data (e.g. username already taken). Turned into 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
