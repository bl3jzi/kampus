package pl.bl3jzi.kampus.group;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.bl3jzi.kampus.common.ResourceNotFoundException;
import pl.bl3jzi.kampus.course.Course;
import pl.bl3jzi.kampus.course.CourseRepository;

@Service
@Transactional(readOnly = true)
public class GroupService {

    private final ClassGroupRepository groupRepository;
    private final CourseRepository courseRepository;

    public GroupService(ClassGroupRepository groupRepository, CourseRepository courseRepository) {
        this.groupRepository = groupRepository;
        this.courseRepository = courseRepository;
    }

    public Page<GroupResponse> findAll(Pageable pageable) {
        return groupRepository.findAllWithCourse(pageable).map(GroupResponse::from);
    }

    public GroupResponse findById(Integer id) {
        return GroupResponse.from(getGroup(id));
    }

    @Transactional
    public GroupResponse create(CreateGroupRequest request) {
        ClassGroup group = new ClassGroup(
                getCourse(request.courseId()),
                request.lecturer(),
                request.dayOfWeek(),
                request.startTime(),
                request.endTime(),
                request.room(),
                request.capacity());
        return GroupResponse.from(groupRepository.save(group));
    }

    @Transactional
    public GroupResponse update(Integer id, CreateGroupRequest request) {
        ClassGroup group = getGroup(id);
        if (request.capacity() < group.getTaken()) {
            throw new CapacityBelowTakenException(request.capacity(), group.getTaken());
        }
        group.update(
                getCourse(request.courseId()),
                request.lecturer(),
                request.dayOfWeek(),
                request.startTime(),
                request.endTime(),
                request.room(),
                request.capacity());
        return GroupResponse.from(group);
    }

    @Transactional
    public void delete(Integer id) {
        groupRepository.delete(getGroup(id));
    }

    private ClassGroup getGroup(Integer id) {
        return groupRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Group", id));
    }

    private Course getCourse(Integer id) {
        return courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course", id));
    }
}
