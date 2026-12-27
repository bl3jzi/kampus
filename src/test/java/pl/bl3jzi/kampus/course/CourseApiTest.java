package pl.bl3jzi.kampus.course;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.DayOfWeek;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import pl.bl3jzi.kampus.IntegrationTest;
import pl.bl3jzi.kampus.group.ClassGroup;
import pl.bl3jzi.kampus.group.ClassGroupRepository;

class CourseApiTest extends IntegrationTest {

    private static final String COURSES_URL = "/api/admin/courses";

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ClassGroupRepository groupRepository;

    @Test
    void createsCourse() throws Exception {
        // given
        String request = courseJson("Bazy danych", 5);

        // when
        ResultActions result = mockMvc.perform(
                post(COURSES_URL).contentType(MediaType.APPLICATION_JSON).content(request));

        // then
        result.andExpect(status().isCreated())
                .andExpect(header().string("Location", COURSES_URL + "/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Bazy danych"))
                .andExpect(jsonPath("$.ects").value(5));
    }

    @Test
    void rejectsInvalidCourse() throws Exception {
        // given
        String request = courseJson(" ", 11);

        // when
        ResultActions result = mockMvc.perform(
                post(COURSES_URL).contentType(MediaType.APPLICATION_JSON).content(request));

        // then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[*].field").value(containsInAnyOrder("name", "ects")));
    }

    @Test
    void rejectsDuplicateNameOnCreate() throws Exception {
        // given
        saveCourse("Bazy danych");
        String request = courseJson("Bazy danych", 5);

        // when
        ResultActions result = mockMvc.perform(
                post(COURSES_URL).contentType(MediaType.APPLICATION_JSON).content(request));

        // then
        result.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DATA_CONFLICT"));
    }

    @Test
    void rejectsDuplicateNameOnUpdate() throws Exception {
        // given
        saveCourse("Bazy danych");
        Integer algorithmsId = saveCourse("Algorytmy");
        String request = courseJson("Bazy danych", 5);

        // when
        ResultActions result = mockMvc.perform(put(COURSES_URL + "/{id}", algorithmsId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request));

        // then
        result.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DATA_CONFLICT"));
    }

    @Test
    void returnsNotFoundForMissingCourse() throws Exception {
        // given
        int missingId = 999;

        // when
        ResultActions result = mockMvc.perform(get(COURSES_URL + "/{id}", missingId));

        // then
        result.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void returnsRequestedPageOfCourses() throws Exception {
        // given
        saveCourse("Bazy danych");
        saveCourse("Algorytmy");

        // when
        ResultActions result =
                mockMvc.perform(get(COURSES_URL).param("size", "1").param("sort", "name"));

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Algorytmy"))
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    void updatesCourse() throws Exception {
        // given
        Integer courseId = saveCourse("Algebra");
        String request = courseJson("Analiza", 6);

        // when
        mockMvc.perform(put(COURSES_URL + "/{id}", courseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk());

        // then
        mockMvc.perform(get(COURSES_URL + "/{id}", courseId))
                .andExpect(jsonPath("$.name").value("Analiza"))
                .andExpect(jsonPath("$.ects").value(6));
    }

    @Test
    void deletesCourseWithItsGroups() throws Exception {
        // given
        Course course = courseRepository.save(new Course("Algebra", 4));
        groupRepository.save(new ClassGroup(
                course, "Anna Nowak", DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(12, 0), "204", 15));

        // when
        ResultActions result = mockMvc.perform(delete(COURSES_URL + "/{id}", course.getId()));

        // then
        result.andExpect(status().isNoContent());
        assertThat(courseRepository.count()).isZero();
        assertThat(groupRepository.count()).isZero();
    }

    private Integer saveCourse(String name) {
        return courseRepository.save(new Course(name, 5)).getId();
    }

    private String courseJson(String name, int ects) {
        return """
                {"name": "%s", "ects": %d}
                """.formatted(name, ects);
    }
}
