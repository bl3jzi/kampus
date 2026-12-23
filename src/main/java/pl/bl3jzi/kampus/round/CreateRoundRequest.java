package pl.bl3jzi.kampus.round;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record CreateRoundRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull Instant startsAt,
        @NotNull Instant endsAt) {

    @AssertTrue(message = "endsAt must be after startsAt")
    boolean isPeriodValid() {
        return startsAt == null || endsAt == null || endsAt.isAfter(startsAt);
    }
}
