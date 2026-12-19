package dev.flashcards.application.deck;

import java.util.List;

import dev.flashcards.domain.deck.Deck;
import dev.flashcards.infrastructure.repositories.interfaces.DeckRepository;

public final class DeckListUseCase {

    private final DeckRepository deckRepository;

    public DeckListUseCase(DeckRepository deckRepository) {
        this.deckRepository = deckRepository;
    }

    public List<Deck> execute() {
        return this.deckRepository.findAll();
    }
}