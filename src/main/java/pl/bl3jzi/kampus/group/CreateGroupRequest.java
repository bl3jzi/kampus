package pl.bl3jzi.kampus.group;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record CreateGroupRequest(
        @NotNull Integer courseId,
        @NotBlank @Size(max = 200) String lecturer,
        @NotNull DayOfWeek dayOfWeek,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        @NotBlank @Size(max = 50) String room,
        @NotNull @Positive Integer capacity) {

    @AssertTrue(message = "endTime must be after startTime")
    boolean isPeriodValid() {
        return startTime == null || endTime == null || endTime.isAfter(startTime);
    }
}
