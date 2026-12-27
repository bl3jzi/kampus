package pl.bl3jzi.kampus.course;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import pl.bl3jzi.kampus.common.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void mapsCoursesToResponses() {
        // given
        Pageable pageable = PageRequest.of(0, 10);
        given(courseRepository.findAll(pageable)).willReturn(new PageImpl<>(List.of(new Course("Algebra", 4))));

        // when
        Page<CourseResponse> courses = courseService.findAll(pageable);

        // then
        assertThat(courses.getContent()).containsExactly(new CourseResponse(null, "Algebra", 4));
    }

    @Test
    void savesNewCourse() {
        // given
        given(courseRepository.save(any(Course.class))).will(returnsFirstArg());

        // when
        CourseResponse response = courseService.create(new CreateCourseRequest("Algebra", 4));

        // then
        assertThat(response).isEqualTo(new CourseResponse(null, "Algebra", 4));
        then(courseRepository).should().save(any(Course.class));
    }

    @Test
    void updatesExistingCourse() {
        // given
        Course course = new Course("Algebra", 4);
        given(courseRepository.findById(1)).willReturn(Optional.of(course));

        // when
        courseService.update(1, new CreateCourseRequest("Analiza", 6));

        // then
        assertThat(course.getName()).isEqualTo("Analiza");
        assertThat(course.getEcts()).isEqualTo(6);
    }

    @Test
    void deletesExistingCourse() {
        // given
        Course course = new Course("Algebra", 4);
        given(courseRepository.findById(1)).willReturn(Optional.of(course));

        // when
        courseService.delete(1);

        // then
        then(courseRepository).should().delete(course);
    }

    @Test
    void doesNotDeleteMissingCourse() {
        // given
        given(courseRepository.findById(1)).willReturn(Optional.empty());

        // when
        Throwable thrown = catchThrowable(() -> courseService.delete(1));

        // then
        assertThat(thrown).isInstanceOf(ResourceNotFoundException.class).hasMessage("Course 1 not found");
        then(courseRepository).should(never()).delete(any());
    }
}
