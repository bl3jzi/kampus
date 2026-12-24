package pl.bl3jzi.kampus.round;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.bl3jzi.kampus.common.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class RoundService {

    private final EnrollmentRoundRepository roundRepository;

    public RoundService(EnrollmentRoundRepository roundRepository) {
        this.roundRepository = roundRepository;
    }

    public Page<RoundResponse> findAll(Pageable pageable) {
        return roundRepository.findAll(pageable).map(RoundResponse::from);
    }

    public RoundResponse findById(Integer id) {
        return RoundResponse.from(getRound(id));
    }

    @Transactional
    public RoundResponse create(CreateRoundRequest request) {
        EnrollmentRound round = new EnrollmentRound(request.name(), request.startsAt(), request.endsAt());
        return RoundResponse.from(roundRepository.save(round));
    }

    @Transactional
    public RoundResponse update(Integer id, CreateRoundRequest request) {
        EnrollmentRound round = getRound(id);
        round.update(request.name(), request.startsAt(), request.endsAt());
        return RoundResponse.from(round);
    }

    @Transactional
    public void delete(Integer id) {
        roundRepository.delete(getRound(id));
    }

    private EnrollmentRound getRound(Integer id) {
        return roundRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Round", id));
    }
}
