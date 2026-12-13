package pl.gran.gran.service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pl.gran.gran.dto.ElevationPoint;
import pl.gran.gran.dto.NewTrail;
import pl.gran.gran.dto.TrailDetails;
import pl.gran.gran.model.Trail;
import pl.gran.gran.repository.CruxRepository;
import pl.gran.gran.repository.TrailRepository;

@Service
public class TrailService {

	private static final Pattern POINT = Pattern.compile(
			"\\{\\s*\"d\"\\s*:\\s*([0-9.]+)\\s*,\\s*\"e\"\\s*:\\s*(-?[0-9]+)\\s*\\}");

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
		return TrailDetails.of(
				trail,
				cruxRepository.findByTrailIdOrderByPositionAsc(id),
				parseElevationProfile(trail.getElevationProfile()));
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

	private static List<ElevationPoint> parseElevationProfile(String raw) {
		if (raw == null || raw.isBlank()) {
			return List.of();
		}
		List<ElevationPoint> points = new ArrayList<>();
		Matcher matcher = POINT.matcher(raw);
		while (matcher.find()) {
			points.add(new ElevationPoint(
					Double.parseDouble(matcher.group(1)),
					Integer.parseInt(matcher.group(2))));
		}
		return List.copyOf(points);
	}
}
