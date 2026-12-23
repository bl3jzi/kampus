package pl.bl3jzi.kampus.enrollment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.Generated;
import pl.bl3jzi.kampus.course.Course;
import pl.bl3jzi.kampus.group.ClassGroup;
import pl.bl3jzi.kampus.student.Student;

@Entity
@Table(name = "enrollments")
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id")
    private ClassGroup group;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course course;

    @Generated
    @Column(updatable = false)
    private Instant createdAt;

    protected Enrollment() {}

    public Enrollment(Student student, ClassGroup group) {
        this.student = student;
        this.group = group;
        this.course = group.getCourse();
    }

    public Integer getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public ClassGroup getGroup() {
        return group;
    }

    public Course getCourse() {
        return course;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
