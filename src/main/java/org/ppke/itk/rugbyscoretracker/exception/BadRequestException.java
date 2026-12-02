package org.ppke.itk.rugbyscoretracker.exception;

/** Thrown for business rules that simple annotations cannot check. Turned into 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
