package pl.bl3jzi.kampus.group;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.DayOfWeek;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.ResultActions;
import pl.bl3jzi.kampus.IntegrationTest;
import pl.bl3jzi.kampus.course.Course;
import pl.bl3jzi.kampus.course.CourseRepository;

class GroupApiTest extends IntegrationTest {

    private static final String GROUPS_URL = "/api/admin/groups";

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ClassGroupRepository groupRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void createsGroupWithMondayStoredAsOne() throws Exception {
        // given
        Course course = saveCourse();
        String request = groupJson(course.getId(), 15);

        // when
        ResultActions result = mockMvc.perform(
                post(GROUPS_URL).contentType(MediaType.APPLICATION_JSON).content(request));

        // then
        result.andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseName").value("Bazy danych"))
                .andExpect(jsonPath("$.dayOfWeek").value("MONDAY"))
                .andExpect(jsonPath("$.capacity").value(15))
                .andExpect(jsonPath("$.taken").value(0));
        assertThat(jdbcTemplate.queryForObject("SELECT day_of_week FROM class_groups", Integer.class))
                .isEqualTo(1);
    }

    @Test
    void rejectsGroupForMissingCourse() throws Exception {
        // given
        String request = groupJson(999, 15);

        // when
        ResultActions result = mockMvc.perform(
                post(GROUPS_URL).contentType(MediaType.APPLICATION_JSON).content(request));

        // then
        result.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void rejectsGroupEndingBeforeStart() throws Exception {
        // given
        Course course = saveCourse();
        String request = groupJson(course.getId(), "09:00", 15);

        // when
        ResultActions result = mockMvc.perform(
                post(GROUPS_URL).contentType(MediaType.APPLICATION_JSON).content(request));

        // then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].field").value("periodValid"));
    }

    @Test
    void rejectsZeroCapacity() throws Exception {
        // given
        Course course = saveCourse();
        String request = groupJson(course.getId(), 0);

        // when
        ResultActions result = mockMvc.perform(
                post(GROUPS_URL).contentType(MediaType.APPLICATION_JSON).content(request));

        // then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0].field").value("capacity"));
    }

    @Test
    void allowsCapacityEqualToTaken() throws Exception {
        // given
        Course course = saveCourse();
        Integer groupId = saveGroup(course, 15);
        setTaken(groupId, 10);
        String request = groupJson(course.getId(), 10);

        // when
        ResultActions result = mockMvc.perform(put(GROUPS_URL + "/{id}", groupId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request));

        // then
        result.andExpect(status().isOk()).andExpect(jsonPath("$.capacity").value(10));
    }

    @Test
    void rejectsCapacityBelowTaken() throws Exception {
        // given
        Course course = saveCourse();
        Integer groupId = saveGroup(course, 15);
        setTaken(groupId, 10);
        String request = groupJson(course.getId(), 9);

        // when
        ResultActions result = mockMvc.perform(put(GROUPS_URL + "/{id}", groupId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request));

        // then
        result.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CAPACITY_BELOW_TAKEN"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"foo", "na-me"})
    void rejectsInvalidSort(String sort) throws Exception {
        // given
        saveGroup(saveCourse(), 15);

        // when
        ResultActions result = mockMvc.perform(get(GROUPS_URL).param("sort", sort));

        // then
        result.andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_SORT"));
    }

    private Course saveCourse() {
        return courseRepository.save(new Course("Bazy danych", 5));
    }

    private Integer saveGroup(Course course, int capacity) {
        ClassGroup group = new ClassGroup(
                course, "Anna Nowak", DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(12, 0), "204", capacity);
        return groupRepository.save(group).getId();
    }

    private void setTaken(Integer groupId, int taken) {
        jdbcTemplate.update("UPDATE class_groups SET taken = ? WHERE id = ?", taken, groupId);
    }

    private String groupJson(Integer courseId, int capacity) {
        return groupJson(courseId, "12:00", capacity);
    }

    private String groupJson(Integer courseId, String endTime, int capacity) {
        return """
                {
                  "courseId": %d,
                  "lecturer": "Anna Nowak",
                  "dayOfWeek": "MONDAY",
                  "startTime": "10:00",
                  "endTime": "%s",
                  "room": "204",
                  "capacity": %d
                }
                """.formatted(courseId, endTime, capacity);
    }
}
