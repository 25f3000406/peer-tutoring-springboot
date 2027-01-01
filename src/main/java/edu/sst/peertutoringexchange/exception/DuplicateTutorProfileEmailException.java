package edu.sst.peertutoringexchange.exception;

public class DuplicateTutorProfileEmailException extends RuntimeException {
    public DuplicateTutorProfileEmailException() {
        super("Contact email already belongs to another tutor profile");
    }
}
