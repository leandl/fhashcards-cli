package dev.flashcards.presentation.cli.handler;

import java.util.List;

import dev.flashcards.application.deck.DeckListUseCase;
import dev.flashcards.domain.deck.Deck;
import dev.flashcards.presentation.cli.CommandArguments;
import dev.flashcards.presentation.cli.CommandHandler;
import dev.flashcards.presentation.cli.Terminal;

public final class DeckListHandler implements CommandHandler {

    private static final String EMPTY_MESSAGE = "Nenhum baralho cadastrado.";

    private final DeckListUseCase deckListUseCase;
    private final Terminal terminal;

    public DeckListHandler(DeckListUseCase deckListUseCase, Terminal terminal) {
        this.deckListUseCase = deckListUseCase;
        this.terminal = terminal;
    }

    @Override
    public void handle(CommandArguments arguments) {
        arguments.allowPositionals(0);
        arguments.allowOptions();

        List<Deck> decks = deckListUseCase.execute();

        if (decks.isEmpty()) {
            terminal.println(EMPTY_MESSAGE);
            return;
        }

        terminal.println("Baralhos: ");
        decks.forEach(this::print);
    }

    private void print(Deck deck) {
        terminal.println("[" + deck.getId() + "] " + deck.getName() + describe(deck));
    }

    private String describe(Deck deck) {
        return deck.getDescription().isBlank() ? "" : " - " + deck.getDescription();
    }
}