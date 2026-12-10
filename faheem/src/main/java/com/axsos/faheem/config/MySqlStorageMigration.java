package com.axsos.faheem.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Set;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
@DependsOn("entityManagerFactory")
public class MySqlStorageMigration implements InitializingBean {
    private static final Set<String> SMALL_BLOBS = Set.of("tinyblob", "blob", "mediumblob");
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;

    public MySqlStorageMigration(JdbcTemplate jdbc, TransactionTemplate transaction) {
        this.jdbc = jdbc;
        this.transaction = transaction;
    }

    @Override
    public void afterPropertiesSet() {
        Boolean hasLegacyTeacherColumn = jdbc.execute((ConnectionCallback<Boolean>) connection -> {
            if (!"MySQL".equalsIgnoreCase(connection.getMetaData().getDatabaseProductName())) {
                return false;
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
                // New student records use the join table and must be able to omit the old foreign key.
                String legacyNullable = legacyTeacherNullable(connection);
                if ("NO".equals(legacyNullable)) {
                    statement.executeUpdate("alter table students modify column teacher_id bigint null");
                }
                return !legacyNullable.isEmpty();
            }
        });
        if (Boolean.TRUE.equals(hasLegacyTeacherColumn)) {
            migrateTeacherLinks();
        }
    }

    private String legacyTeacherNullable(Connection connection) throws SQLException {
        try (var statement = connection.createStatement();
             var result = statement.executeQuery("""
                     select is_nullable from information_schema.columns
                     where table_schema = database() and table_name = 'students' and column_name = 'teacher_id'
                     """)) {
            return result.next() ? result.getString(1) : "";
        }
    }

    private void migrateTeacherLinks() {
        transaction.executeWithoutResult(status -> {
            // Lock legacy rows so concurrent startups cannot copy the same links.
            jdbc.queryForList("select id from students where teacher_id is not null for update", Long.class);
            jdbc.update("""
                    insert into student_teachers (student_id, teacher_id)
                    select student.id, student.teacher_id from students student
                    where student.teacher_id is not null and not exists (
                        select 1 from student_teachers link
                        where link.student_id = student.id and link.teacher_id = student.teacher_id
                    )
                    """);
            // Clear copied values in the same transaction so a later unlink stays removed across restarts.
            jdbc.update("update students set teacher_id = null where teacher_id is not null");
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
