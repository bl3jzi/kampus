package pl.bl3jzi.kampus.student;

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
import pl.bl3jzi.kampus.course.Course;
import pl.bl3jzi.kampus.course.CourseRepository;
import pl.bl3jzi.kampus.enrollment.Enrollment;
import pl.bl3jzi.kampus.enrollment.EnrollmentRepository;
import pl.bl3jzi.kampus.group.ClassGroup;
import pl.bl3jzi.kampus.group.ClassGroupRepository;

class StudentApiTest extends IntegrationTest {

    private static final String STUDENTS_URL = "/api/admin/students";

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ClassGroupRepository groupRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Test
    void createsStudentWithGeneratedIndexNumber() throws Exception {
        // given
        String request = studentJson("Jan", "jan@kampus.test");

        // when
        ResultActions result = mockMvc.perform(
                post(STUDENTS_URL).contentType(MediaType.APPLICATION_JSON).content(request));

        // then
        result.andExpect(status().isCreated())
                .andExpect(header().string("Location", STUDENTS_URL + "/1"))
                .andExpect(jsonPath("$.indexNumber").value("100000"))
                .andExpect(jsonPath("$.firstName").value("Jan"))
                .andExpect(jsonPath("$.lastName").value("Nowak"))
                .andExpect(jsonPath("$.email").value("jan@kampus.test"));
    }

    @Test
    void rejectsInvalidEmail() throws Exception {
        // given
        String request = studentJson("Jan", "not-an-email");

        // when
        ResultActions result = mockMvc.perform(
                post(STUDENTS_URL).contentType(MediaType.APPLICATION_JSON).content(request));

        // then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0].field").value("email"));
    }

    @Test
    void rejectsDuplicateEmailIgnoringCase() throws Exception {
        // given
        saveStudent("jan@kampus.test");
        String request = studentJson("Jan", "JAN@kampus.test");

        // when
        ResultActions result = mockMvc.perform(
                post(STUDENTS_URL).contentType(MediaType.APPLICATION_JSON).content(request));

        // then
        result.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DATA_CONFLICT"));
    }

    @Test
    void updatesStudentWithoutChangingIndexNumber() throws Exception {
        // given
        Student student = saveStudent("jan@kampus.test");
        String request = studentJson("Adam", "adam@kampus.test");

        // when
        mockMvc.perform(put(STUDENTS_URL + "/{id}", student.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk());

        // then
        mockMvc.perform(get(STUDENTS_URL + "/{id}", student.getId()))
                .andExpect(jsonPath("$.firstName").value("Adam"))
                .andExpect(jsonPath("$.email").value("adam@kampus.test"))
                .andExpect(jsonPath("$.indexNumber").value(student.getIndexNumber()));
    }

    @Test
    void deletesStudent() throws Exception {
        // given
        Student student = saveStudent("jan@kampus.test");

        // when
        mockMvc.perform(delete(STUDENTS_URL + "/{id}", student.getId())).andExpect(status().isNoContent());

        // then
        mockMvc.perform(get(STUDENTS_URL + "/{id}", student.getId())).andExpect(status().isNotFound());
    }

    @Test
    void doesNotDeleteEnrolledStudent() throws Exception {
        // given
        Student student = saveStudent("jan@kampus.test");
        enrollmentRepository.save(new Enrollment(student, saveGroup()));

        // when
        ResultActions result = mockMvc.perform(delete(STUDENTS_URL + "/{id}", student.getId()));

        // then
        result.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DATA_CONFLICT"));
    }

    private Student saveStudent(String email) {
        return studentRepository.save(new Student("Jan", "Nowak", email));
    }

    private ClassGroup saveGroup() {
        Course course = courseRepository.save(new Course("Algebra", 4));
        return groupRepository.save(new ClassGroup(
                course, "Anna Nowak", DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(12, 0), "204", 15));
    }

    private String studentJson(String firstName, String email) {
        return """
                {"firstName": "%s", "lastName": "Nowak", "email": "%s"}
                """.formatted(firstName, email);
    }
}
