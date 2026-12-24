package pl.bl3jzi.kampus.course;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public PagedModel<CourseResponse> findAll(Pageable pageable) {
        return new PagedModel<>(courseService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public CourseResponse findById(@PathVariable Integer id) {
        return courseService.findById(id);
    }

    @PostMapping
    public ResponseEntity<CourseResponse> create(@Valid @RequestBody CreateCourseRequest request) {
        CourseResponse course = courseService.create(request);
        return ResponseEntity.created(URI.create("/api/admin/courses/" + course.id())).body(course);
    }

    @PutMapping("/{id}")
    public CourseResponse update(@PathVariable Integer id, @Valid @RequestBody CreateCourseRequest request) {
        return courseService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        courseService.delete(id);
    }
}
