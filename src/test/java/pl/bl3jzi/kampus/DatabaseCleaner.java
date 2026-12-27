package pl.bl3jzi.kampus;

import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.JdbcTemplate;

@TestComponent
class DatabaseCleaner {

    private final JdbcTemplate jdbcTemplate;

    DatabaseCleaner(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    void clean() {
        jdbcTemplate.execute(
                """
                TRUNCATE students, courses, class_groups, enrollment_rounds, enrollments
                RESTART IDENTITY CASCADE
                """);
    }
}
