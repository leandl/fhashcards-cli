package dev.flashcards.application.deck;

import dev.flashcards.domain.deck.Deck;
import dev.flashcards.application.deck.exception.DeckNotFoundException;
import dev.flashcards.infrastructure.repositories.interfaces.DeckRepository;

public final class DeckDeleteUseCase {

    private final DeckRepository decks;

    public DeckDeleteUseCase(DeckRepository decks) {
        this.decks = decks;
    }

    public Deck execute(long id) {
        Deck deck = decks.findById(id)
            .orElseThrow(() -> new DeckNotFoundException(id));

        decks.remove(id);
        return deck;
    }
}