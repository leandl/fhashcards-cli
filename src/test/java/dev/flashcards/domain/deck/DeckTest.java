package dev.flashcards.domain.deck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import dev.flashcards.domain.DomainException;

class DeckTest {

    private static final LocalDateTime NOW =
        LocalDateTime.of(2026, 12, 17, 10, 0);

    private static final LocalDateTime CREATED_AT =
        LocalDateTime.of(2026, 12, 17, 10, 0);

    private static final LocalDateTime UPDATED_AT =
        LocalDateTime.of(2026, 12, 17, 11, 0);

    @Nested
    @DisplayName("Create")
    class Create {

        @Test
        @DisplayName("should create a deck without id and with the given date")
        void shouldCreateDeck() {
            Deck deck = Deck.create("Java", "Java studies", NOW);

            assertNull(deck.getId());
            assertEquals("Java", deck.getName());
            assertEquals("Java studies", deck.getDescription());
            assertEquals(NOW, deck.getCreatedAt());
            assertEquals(NOW, deck.getUpdatedAt());
        }

        @Test
        @DisplayName("should reject null name")
        void shouldRejectNullName() {
            assertThrows(DomainException.class,
                () -> Deck.create(null, "Description", NOW));
        }

        @Test
        @DisplayName("should reject blank name")
        void shouldRejectBlankName() {
            assertThrows(DomainException.class,
                () -> Deck.create("   ", "Description", NOW));
        }

        @Test
        @DisplayName("should reject name longer than the maximum")
        void shouldRejectTooLongName() {
            String longName = "a".repeat(Deck.NAME_MAX_LENGTH + 1);

            assertThrows(DomainException.class,
                () -> Deck.create(longName, "Description", NOW));
        }

        @Test
        @DisplayName("should accept name with the maximum length")
        void shouldAcceptMaxLengthName() {
            String maxName = "a".repeat(Deck.NAME_MAX_LENGTH);

            assertEquals(maxName, Deck.create(maxName, "Description", NOW).getName());
        }

        @Test
        @DisplayName("should trim name")
        void shouldTrimName() {
            Deck deck = Deck.create("  Java  ", "Description", NOW);

            assertEquals("Java", deck.getName());
        }

        @Test
        @DisplayName("should use empty description when null")
        void shouldUseEmptyDescriptionWhenNull() {
            Deck deck = Deck.create("Java", null, NOW);

            assertEquals("", deck.getDescription());
        }

        @Test
        @DisplayName("should trim description")
        void shouldTrimDescription() {
            Deck deck = Deck.create("Java", "  Java studies  ", NOW);

            assertEquals("Java studies", deck.getDescription());
        }
    }

    @Nested
    @DisplayName("Restore")
    class Restore {

        @Test
        @DisplayName("should restore a persisted deck")
        void shouldRestoreDeck() {
            Deck deck = Deck.restore(1L, "Java", "Java studies", CREATED_AT, UPDATED_AT);

            assertEquals(1L, deck.getId());
            assertEquals("Java", deck.getName());
            assertEquals("Java studies", deck.getDescription());
            assertEquals(CREATED_AT, deck.getCreatedAt());
            assertEquals(UPDATED_AT, deck.getUpdatedAt());
        }
    }
}