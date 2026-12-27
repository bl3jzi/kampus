package pl.bl3jzi.kampus.student;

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
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void mapsStudentsToResponses() {
        // given
        Pageable pageable = PageRequest.of(0, 10);
        Student student = new Student("Jan", "Nowak", "jan@kampus.test");
        given(studentRepository.findAll(pageable)).willReturn(new PageImpl<>(List.of(student)));

        // when
        Page<StudentResponse> students = studentService.findAll(pageable);

        // then
        assertThat(students.getContent())
                .containsExactly(new StudentResponse(null, null, "Jan", "Nowak", "jan@kampus.test"));
    }

    @Test
    void savesNewStudent() {
        // given
        given(studentRepository.save(any(Student.class))).will(returnsFirstArg());

        // when
        StudentResponse response = studentService.create(new CreateStudentRequest("Jan", "Nowak", "jan@kampus.test"));

        // then
        assertThat(response).isEqualTo(new StudentResponse(null, null, "Jan", "Nowak", "jan@kampus.test"));
        then(studentRepository).should().save(any(Student.class));
    }

    @Test
    void updatesExistingStudent() {
        // given
        Student student = new Student("Jan", "Nowak", "jan@kampus.test");
        given(studentRepository.findById(1)).willReturn(Optional.of(student));

        // when
        studentService.update(1, new CreateStudentRequest("Anna", "Mazur", "anna@kampus.test"));

        // then
        assertThat(student.getFirstName()).isEqualTo("Anna");
        assertThat(student.getLastName()).isEqualTo("Mazur");
        assertThat(student.getEmail()).isEqualTo("anna@kampus.test");
    }

    @Test
    void deletesExistingStudent() {
        // given
        Student student = new Student("Jan", "Nowak", "jan@kampus.test");
        given(studentRepository.findById(1)).willReturn(Optional.of(student));

        // when
        studentService.delete(1);

        // then
        then(studentRepository).should().delete(student);
    }

    @Test
    void doesNotDeleteMissingStudent() {
        // given
        given(studentRepository.findById(1)).willReturn(Optional.empty());

        // when
        Throwable thrown = catchThrowable(() -> studentService.delete(1));

        // then
        assertThat(thrown).isInstanceOf(ResourceNotFoundException.class).hasMessage("Student 1 not found");
        then(studentRepository).should(never()).delete(any());
    }
}
