package pl.gran.gran.dto;

import java.util.List;

import pl.gran.gran.model.Crux;
import pl.gran.gran.model.Trail;

public record TrailDetails(
		Long id,
		String name,
		String startPoint,
		Double distance,
		double technicalDifficulty,
		double exposure,
		double condition,
		String description,
		List<ElevationPoint> elevationProfile,
		List<Crux> cruxes) {

	public static TrailDetails of(Trail trail, List<Crux> cruxes, List<ElevationPoint> elevationProfile) {
		return new TrailDetails(
				trail.getId(),
				trail.getName(),
				trail.getStartPoint(),
				trail.getDistance(),
				trail.getTechnicalDifficulty(),
				trail.getExposure(),
				trail.getCondition(),
				trail.getDescription(),
				elevationProfile,
				cruxes);
	}

}
