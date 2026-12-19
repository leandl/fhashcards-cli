package dev.flashcards.infrastructure.repositories.interfaces;

import java.util.List;
import java.util.Optional;

import dev.flashcards.domain.deck.Deck;

public interface DeckRepository {
    Deck create(Deck deck);
    Deck update(long id, Deck deck);
    void remove(long id);
    Optional<Deck> findById(long id);
    List<Deck> findAll();
    boolean existsByName(String name);
}