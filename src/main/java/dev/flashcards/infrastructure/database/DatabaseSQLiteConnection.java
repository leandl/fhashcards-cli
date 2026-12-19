package dev.flashcards.infrastructure.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseSQLiteConnection implements DatabaseConnection {

    private final String DATABASE_URI;

    public DatabaseSQLiteConnection(String databaseURI) {
        this.DATABASE_URI = databaseURI;
    }

    public Connection getConnection() throws SQLException {
        Connection connection =
            DriverManager.getConnection(this.DATABASE_URI);

        try (var statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException exception) {
            connection.close();
            throw exception;
        }

        return connection;
    }
}