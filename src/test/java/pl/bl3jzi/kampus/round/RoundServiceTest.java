package pl.bl3jzi.kampus.round;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.time.Instant;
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
import pl.bl3jzi.kampus.common.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class RoundServiceTest {

    private static final Instant STARTS_AT = Instant.parse("2027-02-01T00:00:00Z");
    private static final Instant ENDS_AT = Instant.parse("2027-02-08T00:00:00Z");

    @Mock
    private EnrollmentRoundRepository roundRepository;

    @InjectMocks
    private RoundService roundService;

    @Test
    void mapsRoundsToResponses() {
        // given
        Pageable pageable = PageRequest.of(0, 10);
        EnrollmentRound round = new EnrollmentRound("Tura 1", STARTS_AT, ENDS_AT);
        given(roundRepository.findAll(pageable)).willReturn(new PageImpl<>(List.of(round)));

        // when
        Page<RoundResponse> rounds = roundService.findAll(pageable);

        // then
        assertThat(rounds.getContent()).containsExactly(new RoundResponse(null, "Tura 1", STARTS_AT, ENDS_AT));
    }

    @Test
    void savesNewRound() {
        // given
        given(roundRepository.save(any(EnrollmentRound.class))).will(returnsFirstArg());

        // when
        RoundResponse response = roundService.create(new CreateRoundRequest("Tura 1", STARTS_AT, ENDS_AT));

        // then
        assertThat(response).isEqualTo(new RoundResponse(null, "Tura 1", STARTS_AT, ENDS_AT));
        then(roundRepository).should().save(any(EnrollmentRound.class));
    }

    @Test
    void updatesExistingRound() {
        // given
        EnrollmentRound round = new EnrollmentRound("Tura 1", STARTS_AT, ENDS_AT);
        given(roundRepository.findById(1)).willReturn(Optional.of(round));
        Instant newEndsAt = ENDS_AT.plusSeconds(3600);

        // when
        roundService.update(1, new CreateRoundRequest("Tura 2", STARTS_AT, newEndsAt));

        // then
        assertThat(round.getName()).isEqualTo("Tura 2");
        assertThat(round.getStartsAt()).isEqualTo(STARTS_AT);
        assertThat(round.getEndsAt()).isEqualTo(newEndsAt);
    }

    @Test
    void deletesExistingRound() {
        // given
        EnrollmentRound round = new EnrollmentRound("Tura 1", STARTS_AT, ENDS_AT);
        given(roundRepository.findById(1)).willReturn(Optional.of(round));

        // when
        roundService.delete(1);

        // then
        then(roundRepository).should().delete(round);
    }

    @Test
    void doesNotDeleteMissingRound() {
        // given
        given(roundRepository.findById(1)).willReturn(Optional.empty());

        // when
        Throwable thrown = catchThrowable(() -> roundService.delete(1));

        // then
        assertThat(thrown).isInstanceOf(ResourceNotFoundException.class).hasMessage("Round 1 not found");
        then(roundRepository).should(never()).delete(any());
    }
}
