package dev.flashcards.presentation.cli;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public enum CliCommand {
    DECK_CREATE("deck", "create"),
    DECK_LIST("deck", "list"),
    DECK_DELETE("deck", "delete");
    // CARD_CREATE("card", "create"),
    // CARD_LIST("card", "list"),
    // CARD_DELETE("card", "delete"),
    // STUDY("study"),
    // STATS("stats");

    private final List<String> words;

    CliCommand(String... words) {
        this.words = List.of(words);
    }

    public List<String> words() {
        return words;
    }

    public String usage() {
        return "flash " + String.join(" ", words);
    }

    public static Optional<CliCommand> match(List<String> tokens) {
        return Arrays.stream(values())
                .filter(command -> command.startsAt(tokens))
                .max(Comparator.comparingInt(command -> command.words.size()));
    }

    private boolean startsAt(List<String> tokens) {
        return tokens.size() >= words.size()
                && tokens.subList(0, words.size()).equals(words);
    }
}