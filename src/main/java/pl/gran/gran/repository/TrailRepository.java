package pl.gran.gran.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pl.gran.gran.model.Trail;

public interface TrailRepository extends JpaRepository<Trail, Long> {
	List<Trail> findByDistanceGreaterThanEqualAndDistanceLessThanEqualAndTechnicalDifficultyGreaterThanEqualAndTechnicalDifficultyLessThanEqualAndExposureGreaterThanEqualAndExposureLessThanEqualAndConditionGreaterThanEqualAndConditionLessThanEqual(
			double minDistance,
			double maxDistance,
			double minTechnical,
			double maxTechnical,
			double minExposure,
			double maxExposure,
			double minCondition,
			double maxCondition);
}
