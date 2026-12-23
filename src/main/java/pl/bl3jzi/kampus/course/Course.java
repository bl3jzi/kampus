package pl.bl3jzi.kampus.course;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private int ects;

    protected Course() {}

    public Course(String name, int ects) {
        this.name = name;
        this.ects = ects;
    }

    public Integer getId() {
        return id;
    }

    public void update(String name, int ects) {
        this.name = name;
        this.ects = ects;
    }

    public String getName() {
        return name;
    }

    public int getEcts() {
        return ects;
    }
}
