package pl.gran.gran.trail;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "crux_media")
public class CruxMedia {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "crux_id", nullable = false)
	private Crux crux;

	@Column(name = "submitted_by", nullable = false, length = 200)
	private String submittedBy;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private MediaStatus status;

	@Column(name = "photo_path", length = 300)
	private String photoPath;

	@Column(length = 500)
	private String caption;

	@Column(name = "youtube_id", length = 20)
	private String youtubeId;

	@Column(name = "youtube_start")
	private Integer youtubeStart;

	@Column(name = "youtube_end")
	private Integer youtubeEnd;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "reviewed_at")
	private Instant reviewedAt;

	protected CruxMedia() {
	}

	public CruxMedia(
			Crux crux,
			String submittedBy,
			String photoPath,
			String caption,
			String youtubeId,
			Integer youtubeStart,
			Integer youtubeEnd) {
		this.crux = crux;
		this.submittedBy = submittedBy;
		this.status = MediaStatus.PENDING;
		this.photoPath = photoPath;
		this.caption = blankToNull(caption);
		this.youtubeId = blankToNull(youtubeId);
		this.youtubeStart = youtubeStart;
		this.youtubeEnd = youtubeEnd;
		this.createdAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public Crux getCrux() {
		return crux;
	}

	public String getSubmittedBy() {
		return submittedBy;
	}

	public MediaStatus getStatus() {
		return status;
	}

	public String getPhotoPath() {
		return photoPath;
	}

	public String getCaption() {
		return caption;
	}

	public String getYoutubeId() {
		return youtubeId;
	}

	public Integer getYoutubeStart() {
		return youtubeStart;
	}

	public Integer getYoutubeEnd() {
		return youtubeEnd;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getReviewedAt() {
		return reviewedAt;
	}

	public void approve() {
		this.status = MediaStatus.APPROVED;
		this.reviewedAt = Instant.now();
	}

	public void reject() {
		this.status = MediaStatus.REJECTED;
		this.reviewedAt = Instant.now();
	}

	private static String blankToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}
}
