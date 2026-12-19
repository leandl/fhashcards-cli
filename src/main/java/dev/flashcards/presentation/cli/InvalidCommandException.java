package dev.flashcards.presentation.cli;

public final class InvalidCommandException extends RuntimeException {
    public InvalidCommandException(String message) {
        super(message);
    }
}