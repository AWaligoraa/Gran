package pl.gran.gran.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pl.gran.gran.dto.NewCrux;
import pl.gran.gran.model.Crux;
import pl.gran.gran.model.Trail;
import pl.gran.gran.repository.CruxRepository;
import pl.gran.gran.repository.TrailRepository;
import pl.gran.gran.util.YoutubeIds;

@Service
public class CruxService {

	private final CruxRepository cruxRepository;
	private final TrailRepository trailRepository;

	public CruxService(CruxRepository cruxRepository, TrailRepository trailRepository) {
		this.cruxRepository = cruxRepository;
		this.trailRepository = trailRepository;
	}

	@Transactional(readOnly = true)
	public Crux findById(Long cruxId) {
		return cruxRepository.findById(cruxId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	@Transactional
	public Crux create(Long trailId, NewCrux request) {
		Trail trail = trailRepository.findById(trailId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		int position = request.position() != null ? request.position() : nextPosition(trailId);
		Clip clip = clipFrom(request);
		return cruxRepository.save(new Crux(
				trail,
				request.name().trim(),
				position,
				request.description().trim(),
				clip.youtubeId(),
				clip.youtubeStart(),
				clip.youtubeEnd()));
	}

	@Transactional
	public Crux update(Long cruxId, NewCrux request) {
		Crux crux = findById(cruxId);
		int position = request.position() != null ? request.position() : crux.getPosition();
		Clip clip = clipFrom(request);
		crux.update(
				request.name().trim(),
				position,
				request.description().trim(),
				clip.youtubeId(),
				clip.youtubeStart(),
				clip.youtubeEnd());
		return cruxRepository.save(crux);
	}

	@Transactional
	public void delete(Long cruxId) {
		if (!cruxRepository.existsById(cruxId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
		cruxRepository.deleteById(cruxId);
	}

	private int nextPosition(Long trailId) {
		return cruxRepository.findByTrailIdOrderByPositionAsc(trailId).stream()
				.mapToInt(Crux::getPosition)
				.max()
				.orElse(0) + 1;
	}

	private static Clip clipFrom(NewCrux request) {
		String youtubeId;
		try {
			youtubeId = YoutubeIds.normalize(request.youtubeId());
		} catch (IllegalArgumentException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
		}
		Integer start = request.youtubeStart();
		Integer end = request.youtubeEnd();
		if (youtubeId == null) {
			return new Clip(null, null, null);
		}
		if (start != null && end != null && end <= start) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Koniec musi być po starcie");
		}
		return new Clip(youtubeId, start, end);
	}

	private record Clip(String youtubeId, Integer youtubeStart, Integer youtubeEnd) {
	}
}
