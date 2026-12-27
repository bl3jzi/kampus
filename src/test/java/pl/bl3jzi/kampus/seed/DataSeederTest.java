package pl.bl3jzi.kampus.seed;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.jdbc.JdbcTestUtils;
import pl.bl3jzi.kampus.IntegrationTest;

class DataSeederTest extends IntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private DataSeeder dataSeeder;

    @BeforeEach
    void createSeeder() {
        dataSeeder = new DataSeeder(jdbcTemplate);
    }

    @Test
    void fillsEmptyDatabase() {
        // when
        dataSeeder.run(new DefaultApplicationArguments());

        // then
        assertThat(countRows("students")).isEqualTo(2000);
        assertThat(countRows("courses")).isEqualTo(50);
        assertThat(countRows("class_groups")).isBetween(150, 250);
        assertThat(countActiveRounds()).isEqualTo(1);
    }

    @Test
    void skipsDatabaseWithStudents() {
        // given
        dataSeeder.run(new DefaultApplicationArguments());
        int groupCount = countRows("class_groups");

        // when
        dataSeeder.run(new DefaultApplicationArguments());

        // then
        assertThat(countRows("students")).isEqualTo(2000);
        assertThat(countRows("class_groups")).isEqualTo(groupCount);
        assertThat(countActiveRounds()).isEqualTo(1);
    }

    private int countRows(String table) {
        return JdbcTestUtils.countRowsInTable(jdbcTemplate, table);
    }

    private int countActiveRounds() {
        return JdbcTestUtils.countRowsInTableWhere(
                jdbcTemplate, "enrollment_rounds", "now() BETWEEN starts_at AND ends_at");
    }
}
