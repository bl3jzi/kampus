package pl.bl3jzi.kampus.student;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.bl3jzi.kampus.common.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Page<StudentResponse> findAll(Pageable pageable) {
        return studentRepository.findAll(pageable).map(StudentResponse::from);
    }

    public StudentResponse findById(Integer id) {
        return StudentResponse.from(getStudent(id));
    }

    @Transactional
    public StudentResponse create(CreateStudentRequest request) {
        Student student = new Student(request.firstName(), request.lastName(), request.email());
        return StudentResponse.from(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse update(Integer id, CreateStudentRequest request) {
        Student student = getStudent(id);
        student.update(request.firstName(), request.lastName(), request.email());
        return StudentResponse.from(student);
    }

    @Transactional
    public void delete(Integer id) {
        studentRepository.delete(getStudent(id));
    }

    private Student getStudent(Integer id) {
        return studentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }
}
