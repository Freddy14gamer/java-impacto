package dev.freddy.aula;

import java.sql.*;
import java.util.*;

class PracticeDao implements AutoCloseable {
    private final Connection db;

    PracticeDao(String url) throws SQLException {
        db = DriverManager.getConnection(url);
        try (var statement = db.createStatement()) {
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS attempts(
                    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                    skill VARCHAR(64) NOT NULL,
                    correct BOOLEAN NOT NULL,
                    answered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """);
        }
    }

    void add(String skill,boolean correct) throws SQLException {
        try (var ps = db.prepareStatement("INSERT INTO attempts(skill,correct) VALUES(?,?)")) {
            ps.setString(1,skill);
            ps.setBoolean(2,correct);
            ps.executeUpdate();
        }
    }

    boolean undo() throws SQLException {
        try (var statement = db.createStatement()) {
            return statement.executeUpdate("DELETE FROM attempts WHERE id=(SELECT MAX(id) FROM attempts)") == 1;
        }
    }

    List<Mastery.Attempt> history() throws SQLException {
        var result = new ArrayList<Mastery.Attempt>();
        try (var ps = db.prepareStatement("SELECT skill,correct FROM attempts ORDER BY id");
             var rows = ps.executeQuery()) {
            while (rows.next()) result.add(new Mastery.Attempt(rows.getString(1),rows.getBoolean(2)));
        }
        return List.copyOf(result);
    }

    public void close() throws SQLException { db.close(); }
}
