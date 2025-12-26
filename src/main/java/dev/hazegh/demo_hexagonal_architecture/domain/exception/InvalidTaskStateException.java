package dev.hazegh.demo_hexagonal_architecture.domain.exception;

public class InvalidTaskStateException extends RuntimeException {
    public InvalidTaskStateException(String message) {
        super(message);
    }

    public InvalidTaskStateException(String message, Throwable cause) {
        super(message, cause);
    }
}

