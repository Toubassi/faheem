package com.axsos.faheem.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Set;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@DependsOn("entityManagerFactory")
public class MySqlStorageMigration implements InitializingBean {
    private static final Set<String> SMALL_BLOBS = Set.of("tinyblob", "blob", "mediumblob");
    private final JdbcTemplate jdbc;

    public MySqlStorageMigration(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void afterPropertiesSet() {
        jdbc.execute((ConnectionCallback<Void>) connection -> {
            if (!"MySQL".equalsIgnoreCase(connection.getMetaData().getDatabaseProductName())) {
                return null;
            }
            try (var statement = connection.createStatement()) {
                // Existing databases can retain a smaller BLOB even after Hibernate updates the schema.
                if (SMALL_BLOBS.contains(columnType(connection, "curriculum_files", "content"))) {
                    statement.executeUpdate("alter table curriculum_files modify column content longblob not null");
                }
                // Widen older tutor columns in place so existing chat rows are preserved.
                String replyType = columnType(connection, "tutor_turns", "reply");
                if (!replyType.isEmpty() && !"longtext".equals(replyType)) {
                    statement.executeUpdate("alter table tutor_turns modify column reply longtext not null");
                }
            }
            return null;
        });
    }

    private String columnType(Connection connection, String table, String column) throws SQLException {
        try (var query = connection.prepareStatement("""
                select data_type from information_schema.columns
                where table_schema = database() and table_name = ? and column_name = ?
                """)) {
            query.setString(1, table);
            query.setString(2, column);
            try (var columns = query.executeQuery()) {
                return columns.next() ? columns.getString(1) : "";
            }
        }
    }
}
