package pl.bl3jzi.kampus.group;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record GroupResponse(
        Integer id,
        Integer courseId,
        String courseName,
        String lecturer,
        DayOfWeek dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        String room,
        int capacity,
        int taken) {

    static GroupResponse from(ClassGroup group) {
        return new GroupResponse(
                group.getId(),
                group.getCourse().getId(),
                group.getCourse().getName(),
                group.getLecturer(),
                group.getDayOfWeek(),
                group.getStartTime(),
                group.getEndTime(),
                group.getRoom(),
                group.getCapacity(),
                group.getTaken());
    }
}
