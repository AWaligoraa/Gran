package pl.gran.gran.trail;

import java.time.Instant;

public record CruxMediaView(
		Long id,
		Long cruxId,
		String cruxName,
		String photoUrl,
		String caption,
		String youtubeId,
		Integer youtubeStart,
		Integer youtubeEnd,
		String status,
		String submittedBy,
		Instant createdAt) {

	static CruxMediaView of(CruxMedia media) {
		String photoUrl = media.getPhotoPath() == null
				? null
				: "/uploads/crux-media/" + media.getPhotoPath();
		return new CruxMediaView(
				media.getId(),
				media.getCrux().getId(),
				media.getCrux().getName(),
				photoUrl,
				media.getCaption(),
				media.getYoutubeId(),
				media.getYoutubeStart(),
				media.getYoutubeEnd(),
				media.getStatus().name(),
				media.getSubmittedBy(),
				media.getCreatedAt());
	}
}
