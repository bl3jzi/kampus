package pl.bl3jzi.kampus.round;

import java.time.Instant;

public record RoundResponse(Integer id, String name, Instant startsAt, Instant endsAt) {

    static RoundResponse from(EnrollmentRound round) {
        return new RoundResponse(round.getId(), round.getName(), round.getStartsAt(), round.getEndsAt());
    }
}
