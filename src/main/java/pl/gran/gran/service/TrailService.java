package pl.gran.gran.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pl.gran.gran.dto.NewTrail;
import pl.gran.gran.dto.TrailDetails;
import pl.gran.gran.model.Trail;
import pl.gran.gran.repository.CruxRepository;
import pl.gran.gran.repository.TrailRepository;

@Service
public class TrailService {

	private final TrailRepository trailRepository;
	private final CruxRepository cruxRepository;

	public TrailService(TrailRepository trailRepository, CruxRepository cruxRepository) {
		this.trailRepository = trailRepository;
		this.cruxRepository = cruxRepository;
	}

	@Transactional(readOnly = true)
	public List<Trail> findAll(
			Double minDistance,
			Double maxDistance,
			Double minTechnical,
			Double maxTechnical,
			Double minExposure,
			Double maxExposure,
			Double minCondition,
			Double maxCondition) {
		return trailRepository.findByDistanceGreaterThanEqualAndDistanceLessThanEqualAndTechnicalDifficultyGreaterThanEqualAndTechnicalDifficultyLessThanEqualAndExposureGreaterThanEqualAndExposureLessThanEqualAndConditionGreaterThanEqualAndConditionLessThanEqual(
				minDistance == null ? 0 : minDistance,
				maxDistance == null ? 100 : maxDistance,
				minTechnical == null ? 0 : minTechnical,
				maxTechnical == null ? 5 : maxTechnical,
				minExposure == null ? 0 : minExposure,
				maxExposure == null ? 5 : maxExposure,
				minCondition == null ? 0 : minCondition,
				maxCondition == null ? 5 : maxCondition);
	}

	@Transactional(readOnly = true)
	public TrailDetails findById(Long id) {
		Trail trail = trailRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		return TrailDetails.of(trail, cruxRepository.findByTrailIdOrderByPositionAsc(id));
	}

	@Transactional
	public Trail create(NewTrail request) {
		return trailRepository.save(new Trail(
				request.name(),
				request.startPoint(),
				request.distance(),
				request.technicalDifficulty(),
				request.exposure(),
				request.condition(),
				request.mapUrl(),
				request.description()));
	}

	@Transactional
	public Trail update(Long id, NewTrail request) {
		Trail trail = trailRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		trail.update(
				request.name(),
				request.startPoint(),
				request.distance(),
				request.technicalDifficulty(),
				request.exposure(),
				request.condition(),
				request.mapUrl(),
				request.description());
		return trailRepository.save(trail);
	}

	@Transactional
	public void delete(Long id) {
		if (!trailRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
		cruxRepository.deleteByTrailId(id);
		trailRepository.deleteById(id);
	}
}
