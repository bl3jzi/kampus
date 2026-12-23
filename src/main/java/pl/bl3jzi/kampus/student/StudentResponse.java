package pl.bl3jzi.kampus.student;

public record StudentResponse(Integer id, String indexNumber, String firstName, String lastName, String email) {

    static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getIndexNumber(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail());
    }
}
