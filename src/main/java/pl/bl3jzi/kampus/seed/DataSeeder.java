package pl.bl3jzi.kampus.seed;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("seed")
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private static final int STUDENT_COUNT = 2000;
    private static final int BATCH_SIZE = 500;
    private static final int GROUP_HOURS = 2;

    private static final List<String> FIRST_NAMES =
            List.of("Anna", "Jan", "Maria", "Piotr", "Zofia", "Adam", "Ewa", "Tomasz", "Julia", "Marek");
    private static final List<String> LAST_NAMES = List.of(
            "Nowak", "Wójcik", "Mazur", "Krawczyk", "Zając", "Król", "Wieczorek", "Wróbel", "Dudek", "Pawlak");
    private static final List<String> SUBJECTS = List.of(
            "Algorytmy",
            "Bazy danych",
            "Analiza matematyczna",
            "Algebra",
            "Systemy operacyjne",
            "Sieci komputerowe",
            "Programowanie",
            "Statystyka",
            "Grafika komputerowa",
            "Inżynieria oprogramowania");
    private static final List<String> LEVELS = List.of("I", "II", "III", "IV", "V");

    private final JdbcTemplate jdbcTemplate;
    private final Random random = new Random(42);

    public DataSeeder(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (hasStudents()) {
            log.info("Seed skipped: students already exist");
            return;
        }
        insertStudents();
        insertCourses();
        int groupCount = insertGroups();
        insertActiveRound();
        log.info("Seeded {} students and {} groups", STUDENT_COUNT, groupCount);
    }

    private boolean hasStudents() {
        return jdbcTemplate.queryForObject("SELECT EXISTS (SELECT 1 FROM students)", Boolean.class);
    }

    private void insertStudents() {
        List<StudentRow> students = new ArrayList<>();
        for (int number = 1; number <= STUDENT_COUNT; number++) {
            String email = "student%d@kampus.test".formatted(number);
            students.add(new StudentRow(pick(FIRST_NAMES), pick(LAST_NAMES), email));
        }
        jdbcTemplate.batchUpdate(
                "INSERT INTO students (first_name, last_name, email) VALUES (?, ?, ?)",
                students,
                BATCH_SIZE,
                (statement, student) -> {
                    statement.setString(1, student.firstName());
                    statement.setString(2, student.lastName());
                    statement.setString(3, student.email());
                });
    }

    private void insertCourses() {
        List<CourseRow> courses = new ArrayList<>();
        for (String subject : SUBJECTS) {
            for (String level : LEVELS) {
                courses.add(new CourseRow(subject + " " + level, random.nextInt(1, 11)));
            }
        }
        jdbcTemplate.batchUpdate(
                "INSERT INTO courses (name, ects) VALUES (?, ?)", courses, BATCH_SIZE, (statement, course) -> {
                    statement.setString(1, course.name());
                    statement.setInt(2, course.ects());
                });
    }

    private int insertGroups() {
        List<Integer> courseIds = jdbcTemplate.queryForList("SELECT id FROM courses ORDER BY id", Integer.class);
        List<GroupRow> groups = new ArrayList<>();
        for (int courseId : courseIds) {
            int groupsInCourse = random.nextInt(3, 6);
            for (int i = 0; i < groupsInCourse; i++) {
                groups.add(randomGroup(courseId));
            }
        }
        jdbcTemplate.batchUpdate(
                """
                INSERT INTO class_groups (course_id, lecturer, day_of_week, start_time, end_time, room, capacity)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                groups,
                BATCH_SIZE,
                (statement, group) -> {
                    statement.setInt(1, group.courseId());
                    statement.setString(2, group.lecturer());
                    statement.setInt(3, group.dayOfWeek());
                    statement.setObject(4, group.startTime());
                    statement.setObject(5, group.endTime());
                    statement.setString(6, group.room());
                    statement.setInt(7, group.capacity());
                });
        return groups.size();
    }

    private GroupRow randomGroup(int courseId) {
        LocalTime start = LocalTime.of(random.nextInt(8, 19), 0);
        return new GroupRow(
                courseId,
                pick(FIRST_NAMES) + " " + pick(LAST_NAMES),
                random.nextInt(1, 6),
                start,
                start.plusHours(GROUP_HOURS),
                String.valueOf(random.nextInt(100, 400)),
                random.nextInt(15, 31));
    }

    private void insertActiveRound() {
        jdbcTemplate.update(
                """
                INSERT INTO enrollment_rounds (name, starts_at, ends_at)
                VALUES ('Tura testowa', now() - interval '1 day', now() + interval '30 days')
                """);
    }

    private String pick(List<String> values) {
        return values.get(random.nextInt(values.size()));
    }
}
