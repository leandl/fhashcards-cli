package dev.flashcards;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import io.github.cdimascio.dotenv.Dotenv;

import dev.flashcards.application.ApplicationException;
import dev.flashcards.application.deck.DeckCreateUseCase;
import dev.flashcards.application.deck.DeckDeleteUseCase;
import dev.flashcards.application.deck.DeckListUseCase;
import dev.flashcards.domain.DomainException;
import dev.flashcards.infrastructure.database.DatabaseInitializer;
import dev.flashcards.infrastructure.database.DatabaseSQLiteConnection;
import dev.flashcards.infrastructure.repositories.interfaces.DeckRepository;
import dev.flashcards.infrastructure.repositories.sqlite.SqliteDeckRepository;

import dev.flashcards.presentation.cli.CliCommand;
import dev.flashcards.presentation.cli.CommandHandler;
import dev.flashcards.presentation.cli.CommandRouter;
import dev.flashcards.presentation.cli.Terminal;

import dev.flashcards.presentation.cli.handler.DeckCreateHandler;
import dev.flashcards.presentation.cli.handler.DeckDeleteHandler;
import dev.flashcards.presentation.cli.handler.DeckListHandler;

public final class Main {

    private static final int EXIT_OK = 0;
    private static final int EXIT_USER_ERROR = 1;
    private static final int EXIT_UNEXPECTED_ERROR = 2;

    private static final String ENV_DIRECTORY = ".";
    private static final String ENV_FILENAME = ".env";
    private static final String ENV_DATABASE_URI = "FLASHCARDS_DATABASE_URI";

    private Main() {
    }

    public static void main(String[] args) {
        int exitCode = run(args);
        if (exitCode != EXIT_OK) {
            System.exit(exitCode);
        }
    }

    private static int run(String[] args) {
        try {
            buildRouter().route(List.of(args));
            return EXIT_OK;
        } catch (ApplicationException | DomainException e) {
            System.err.println(e.getMessage());
            return EXIT_USER_ERROR;
        } catch (RuntimeException e) {
            System.err.println("Erro inesperado: " + e.getMessage());
            e.printStackTrace();
            return EXIT_UNEXPECTED_ERROR;
        }
    }

    private static CommandRouter buildRouter() {
        DatabaseSQLiteConnection connection = new DatabaseSQLiteConnection(databaseUri());
        new DatabaseInitializer(connection).initialize();

        Terminal terminal = new Terminal(
                new BufferedReader(new InputStreamReader(System.in)), System.out);

        DeckRepository deckRepository = new SqliteDeckRepository(connection);

        // DeckUseCase
        DeckCreateUseCase deckCreate = new DeckCreateUseCase(deckRepository);
        DeckListUseCase deckList = new DeckListUseCase(deckRepository);
        DeckDeleteUseCase deckDelete = new DeckDeleteUseCase(deckRepository);

        Map<CliCommand, CommandHandler> handlers = new EnumMap<>(CliCommand.class);
        handlers.put(CliCommand.DECK_CREATE, new DeckCreateHandler(deckCreate, terminal));
        handlers.put(CliCommand.DECK_LIST, new DeckListHandler(deckList, terminal));
        handlers.put(CliCommand.DECK_DELETE, new DeckDeleteHandler(deckDelete, terminal));

        return new CommandRouter(handlers);
    }

    private static String databaseUri() {
        return Dotenv.configure()
                .directory(ENV_DIRECTORY)
                .filename(ENV_FILENAME)
                .ignoreIfMissing()
                .load()
                .get(ENV_DATABASE_URI);
    }
}