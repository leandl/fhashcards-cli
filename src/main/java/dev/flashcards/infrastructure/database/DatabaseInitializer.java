package dev.flashcards.infrastructure.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;


public final class DatabaseInitializer {

    private static final String SCHEMA_RESOURCE = "/database/schema.sql";
    private static final String DATA_DIRECTORY = "./data";
    private static final String STATEMENT_SEPARATOR = ";";

    private final DatabaseConnection databaseConnection;

    public DatabaseInitializer(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public void initialize() {
        try {
            Files.createDirectories(Path.of(DATA_DIRECTORY));
            execute(loadSchema());
        } catch (IOException | SQLException exception) {
            throw new PersistenceException("Falha ao inicializar o banco de dados.", exception);
        }
    }

    private void execute(String schema) throws SQLException {
        try (
            Connection connection = databaseConnection.getConnection();
            Statement statement = connection.createStatement()
        ) {
            for (String sql : schema.split(STATEMENT_SEPARATOR)) {
                runIfNotBlank(statement, sql);
            }
        }
    }

    private void runIfNotBlank(Statement statement, String sql) throws SQLException {
        if (!sql.isBlank()) {
            statement.execute(sql);
        }
    }

    private String loadSchema() throws IOException {
        try (InputStream input = getClass().getResourceAsStream(SCHEMA_RESOURCE)) {
            if (input == null) {
                throw new IOException("Schema não encontrado: " + SCHEMA_RESOURCE);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}