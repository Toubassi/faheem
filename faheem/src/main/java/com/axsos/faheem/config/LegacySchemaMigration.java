package com.axsos.faheem.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(0)
public class LegacySchemaMigration implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    public LegacySchemaMigration(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbc.execute((ConnectionCallback<Void>) connection -> {
            if (!connection.getMetaData().getDatabaseProductName().equals("MySQL")) return null;
            for (String table : List.of("questions", "topics", "learning_path_items")) {
                allowLegacyInserts(connection, table, "difficulty", "VARCHAR(20)");
            }
            // Admin dashboard round 1 signed admins in with a username. Round 3 uses the
            // email, so new admins have no username and the old NOT NULL column must allow NULL.
            allowLegacyInserts(connection, "admins", "username", "VARCHAR(50)");
            return null;
        });
    }

    // Hibernate update leaves removed columns in place. Keep prior values while allowing new inserts.
    private void allowLegacyInserts(Connection connection, String table, String column, String type) throws SQLException {
        boolean required;
        try (var columns = connection.getMetaData().getColumns(connection.getCatalog(), null, table, column)) {
            required = columns.next() && "NO".equals(columns.getString("IS_NULLABLE"));
        }
        if (required) {
            try (var statement = connection.createStatement()) {
                statement.executeUpdate("ALTER TABLE " + table + " MODIFY COLUMN " + column + " " + type + " NULL");
            }
        }
    }
}
