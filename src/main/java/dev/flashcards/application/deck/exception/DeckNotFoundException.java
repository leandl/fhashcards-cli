package dev.flashcards.application.deck.exception;

import dev.flashcards.application.ApplicationException;

public final class DeckNotFoundException extends ApplicationException {

    public DeckNotFoundException(long id) {
        super("Baralho " + id + " não encontrado.");
    }
}