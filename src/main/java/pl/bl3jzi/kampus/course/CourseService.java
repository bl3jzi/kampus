package pl.bl3jzi.kampus.course;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.bl3jzi.kampus.common.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Page<CourseResponse> findAll(Pageable pageable) {
        return courseRepository.findAll(pageable).map(CourseResponse::from);
    }

    public CourseResponse findById(Integer id) {
        return CourseResponse.from(getCourse(id));
    }

    @Transactional
    public CourseResponse update(Integer id, CreateCourseRequest request) {
        Course course = getCourse(id);
        course.update(request.name(), request.ects());
        return CourseResponse.from(course);
    }

    @Transactional
    public CourseResponse create(CreateCourseRequest request) {
        Course course = new Course(request.name(), request.ects());
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public void delete(Integer id) {
        courseRepository.delete(getCourse(id));
    }

    private Course getCourse(Integer id) {
        return courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course", id));
    }
}
