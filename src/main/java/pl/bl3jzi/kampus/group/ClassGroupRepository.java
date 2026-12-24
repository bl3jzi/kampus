package pl.bl3jzi.kampus.group;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ClassGroupRepository extends JpaRepository<ClassGroup, Integer> {

    @Query("SELECT g FROM ClassGroup g JOIN FETCH g.course")
    Page<ClassGroup> findAllWithCourse(Pageable pageable);
}
