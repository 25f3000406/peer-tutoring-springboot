package edu.sst.peertutoringexchange.exception;

public class TutorProfileNotFoundException extends RuntimeException {
    public TutorProfileNotFoundException(Long id) {
        super("Tutor profile " + id + " not found");
    }
}
