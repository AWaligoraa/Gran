package pl.gran.gran.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Table(name = "trail")
@Entity
public class Trail {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String name;
	private String startPoint;
	private Double distance;
	private double technicalDifficulty;
	private double exposure;
	private double condition;

	@Column(length = 2000)
	private String description;

	@Column(name = "elevation_profile", columnDefinition = "TEXT")
	private String elevationProfile;

	protected Trail() {
	}

	public Trail(
			String name,
			String startPoint,
			Double distance,
			double technicalDifficulty,
			double exposure,
			double condition) {
		this(name, startPoint, distance, technicalDifficulty, exposure, condition, null);
	}

	public Trail(
			String name,
			String startPoint,
			Double distance,
			double technicalDifficulty,
			double exposure,
			double condition,
			String description) {
		this.name = name;
		this.startPoint = startPoint;
		this.distance = distance;
		this.technicalDifficulty = technicalDifficulty;
		this.exposure = exposure;
		this.condition = condition;
		this.description = blankToNull(description);
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getStartPoint() {
		return startPoint;
	}

	public Double getDistance() {
		return distance;
	}

	public double getTechnicalDifficulty() {
		return technicalDifficulty;
	}

	public double getExposure() {
		return exposure;
	}

	public double getCondition() {
		return condition;
	}

	public String getDescription() {
		return description;
	}

	public String getElevationProfile() {
		return elevationProfile;
	}

	public void update(
			String name,
			String startPoint,
			Double distance,
			double technicalDifficulty,
			double exposure,
			double condition,
			String description) {
		this.name = name;
		this.startPoint = startPoint;
		this.distance = distance;
		this.technicalDifficulty = technicalDifficulty;
		this.exposure = exposure;
		this.condition = condition;
		this.description = blankToNull(description);
	}

	private static String blankToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}
}
