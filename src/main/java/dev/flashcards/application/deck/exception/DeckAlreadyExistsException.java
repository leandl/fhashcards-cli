package dev.flashcards.application.deck.exception;

import dev.flashcards.application.ApplicationException;

public final class DeckAlreadyExistsException extends ApplicationException {
    public DeckAlreadyExistsException(String name) {
        super("Já existe um baralho chamado '" + name + "'.");
    }
}