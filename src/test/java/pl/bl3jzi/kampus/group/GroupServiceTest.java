package pl.bl3jzi.kampus.group;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.time.DayOfWeek;
import java.time.LocalTime;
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
import org.springframework.test.util.ReflectionTestUtils;
import pl.bl3jzi.kampus.common.ResourceNotFoundException;
import pl.bl3jzi.kampus.course.Course;
import pl.bl3jzi.kampus.course.CourseRepository;

@ExtendWith(MockitoExtension.class)
class GroupServiceTest {

    private static final LocalTime START = LocalTime.of(10, 0);
    private static final LocalTime END = LocalTime.of(12, 0);

    @Mock
    private ClassGroupRepository groupRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private GroupService groupService;

    private final Course course = new Course("Algebra", 4);

    @Test
    void mapsGroupsToResponses() {
        // given
        Pageable pageable = PageRequest.of(0, 10);
        given(groupRepository.findAllWithCourse(pageable)).willReturn(new PageImpl<>(List.of(group(15, 3))));

        // when
        Page<GroupResponse> groups = groupService.findAll(pageable);

        // then
        assertThat(groups.getContent()).containsExactly(response(15, 3));
    }

    @Test
    void savesNewGroup() {
        // given
        given(courseRepository.findById(1)).willReturn(Optional.of(course));
        given(groupRepository.save(any(ClassGroup.class))).will(returnsFirstArg());

        // when
        GroupResponse response = groupService.create(request(15));

        // then
        assertThat(response).isEqualTo(response(15, 0));
        then(groupRepository).should().save(any(ClassGroup.class));
    }

    @Test
    void doesNotSaveGroupForMissingCourse() {
        // given
        given(courseRepository.findById(1)).willReturn(Optional.empty());

        // when
        Throwable thrown = catchThrowable(() -> groupService.create(request(15)));

        // then
        assertThat(thrown).isInstanceOf(ResourceNotFoundException.class).hasMessage("Course 1 not found");
        then(groupRepository).should(never()).save(any());
    }

    @Test
    void allowsCapacityEqualToTaken() {
        // given
        ClassGroup group = group(15, 10);
        given(groupRepository.findById(7)).willReturn(Optional.of(group));
        given(courseRepository.findById(1)).willReturn(Optional.of(course));

        // when
        groupService.update(7, request(10));

        // then
        assertThat(group.getCapacity()).isEqualTo(10);
    }

    @Test
    void rejectsCapacityBelowTaken() {
        // given
        ClassGroup group = group(15, 10);
        given(groupRepository.findById(7)).willReturn(Optional.of(group));

        // when
        Throwable thrown = catchThrowable(() -> groupService.update(7, request(9)));

        // then
        assertThat(thrown).isInstanceOf(CapacityBelowTakenException.class);
        assertThat(group.getCapacity()).isEqualTo(15);
    }

    @Test
    void deletesExistingGroup() {
        // given
        ClassGroup group = group(15, 0);
        given(groupRepository.findById(7)).willReturn(Optional.of(group));

        // when
        groupService.delete(7);

        // then
        then(groupRepository).should().delete(group);
    }

    @Test
    void doesNotDeleteMissingGroup() {
        // given
        given(groupRepository.findById(7)).willReturn(Optional.empty());

        // when
        Throwable thrown = catchThrowable(() -> groupService.delete(7));

        // then
        assertThat(thrown).isInstanceOf(ResourceNotFoundException.class).hasMessage("Group 7 not found");
        then(groupRepository).should(never()).delete(any());
    }

    private ClassGroup group(int capacity, int taken) {
        ClassGroup group = new ClassGroup(course, "Anna Nowak", DayOfWeek.MONDAY, START, END, "204", capacity);
        ReflectionTestUtils.setField(group, "taken", taken);
        return group;
    }

    private CreateGroupRequest request(int capacity) {
        return new CreateGroupRequest(1, "Anna Nowak", DayOfWeek.MONDAY, START, END, "204", capacity);
    }

    private GroupResponse response(int capacity, int taken) {
        return new GroupResponse(
                null, null, "Algebra", "Anna Nowak", DayOfWeek.MONDAY, START, END, "204", capacity, taken);
    }
}
