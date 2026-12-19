package dev.flashcards.application.deck;

import java.time.LocalDateTime;

import dev.flashcards.domain.deck.Deck;
import dev.flashcards.application.deck.exception.DeckAlreadyExistsException;

import dev.flashcards.infrastructure.repositories.interfaces.DeckRepository;

public final class DeckCreateUseCase {

    private final DeckRepository deckRepository;

    public DeckCreateUseCase(DeckRepository deckRepository) {
        this.deckRepository = deckRepository;
    }

    public Deck execute(String name, String description) {
        Deck deck = Deck.create(name, description, LocalDateTime.now());

        if (deckRepository.existsByName(deck.getName())) {
            throw new DeckAlreadyExistsException(deck.getName());
        }

        return deckRepository.create(deck); 
    }
}