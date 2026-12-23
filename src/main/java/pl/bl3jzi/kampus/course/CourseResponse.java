package pl.bl3jzi.kampus.course;

public record CourseResponse(Integer id, String name, Integer ects) {

    static CourseResponse from(Course course) {
        return new CourseResponse(course.getId(), course.getName(), course.getEcts());
    }

}
