package dev.flashcards.domain.deck;

import dev.flashcards.domain.DomainException;
import java.time.LocalDateTime;

public final class Deck {

    public static final int NAME_MAX_LENGTH = 100;

    private final Long id;
    private final String name;
    private final String description;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private Deck(Long id, String name, String description,
                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Novo baralho, ainda sem id (o banco gera). */
    public static Deck create(String name, String description, LocalDateTime now) {
        return new Deck(null, normalizeName(name), normalizeDescription(description), now, now);
    }

    /** Reconstrói um baralho já persistido (usado pelos repositórios). */
    public static Deck restore(long id, String name, String description,
                               LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new Deck(id, name, description, createdAt, updatedAt);
    }

    private static String normalizeName(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) {
            throw new DomainException("O nome do baralho não pode ser vazio.");
        }
        if (trimmed.length() > NAME_MAX_LENGTH) {
            throw new DomainException(
                    "O nome do baralho deve ter no máximo " + NAME_MAX_LENGTH + " caracteres.");
        }
        return trimmed;
    }

    private static String normalizeDescription(String description) {
        return description == null ? "" : description.trim();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}