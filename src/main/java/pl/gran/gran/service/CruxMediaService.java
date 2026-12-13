package pl.gran.gran.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import pl.gran.gran.config.UploadProperties;
import pl.gran.gran.dto.CruxMediaView;
import pl.gran.gran.model.Crux;
import pl.gran.gran.model.CruxMedia;
import pl.gran.gran.model.MediaStatus;
import pl.gran.gran.repository.CruxMediaRepository;
import pl.gran.gran.repository.CruxRepository;
import pl.gran.gran.util.YoutubeIds;

@Service
public class CruxMediaService {

	private static final long MAX_BYTES = 5 * 1024 * 1024;
	private static final Set<String> ALLOWED_TYPES = Set.of(
			MediaType.IMAGE_JPEG_VALUE,
			MediaType.IMAGE_PNG_VALUE,
			"image/webp");

	private final CruxRepository cruxRepository;
	private final CruxMediaRepository cruxMediaRepository;
	private final UploadProperties uploadProperties;

	public CruxMediaService(
			CruxRepository cruxRepository,
			CruxMediaRepository cruxMediaRepository,
			UploadProperties uploadProperties) {
		this.cruxRepository = cruxRepository;
		this.cruxMediaRepository = cruxMediaRepository;
		this.uploadProperties = uploadProperties;
	}

	@Transactional(readOnly = true)
	public List<CruxMediaView> approved(Long cruxId) {
		if (!cruxRepository.existsById(cruxId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
		return cruxMediaRepository
				.findByCruxIdAndStatusOrderByCreatedAtDesc(cruxId, MediaStatus.APPROVED)
				.stream()
				.map(CruxMediaView::of)
				.toList();
	}

	@Transactional
	public CruxMediaView submit(
			Long cruxId,
			MultipartFile photo,
			String caption,
			String youtubeId,
			Integer youtubeStart,
			Integer youtubeEnd,
			Authentication authentication) {
		if (authentication == null || !authentication.isAuthenticated()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		}
		Crux crux = cruxRepository.findById(cruxId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

		boolean hasPhoto = photo != null && !photo.isEmpty();
		String normalizedYoutube;
		try {
			normalizedYoutube = YoutubeIds.normalize(youtubeId);
		} catch (IllegalArgumentException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
		}
		if (!hasPhoto && normalizedYoutube == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dodaj zdjęcie albo film z YouTube");
		}
		if (youtubeStart != null && youtubeStart < 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start filmu nie może być ujemny");
		}
		if (youtubeEnd != null && youtubeEnd < 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Koniec filmu nie może być ujemny");
		}
		if (youtubeStart != null && youtubeEnd != null && youtubeEnd <= youtubeStart) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Koniec musi być po starcie");
		}
		if (normalizedYoutube == null && (youtubeStart != null || youtubeEnd != null)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Podaj YouTube, jeśli ustawiasz czas");
		}

		String storedName = hasPhoto ? storePhoto(photo) : null;
		CruxMedia media = new CruxMedia(
				crux,
				authentication.getName(),
				storedName,
				caption,
				normalizedYoutube,
				youtubeStart,
				youtubeEnd);
		if (isAdmin(authentication)) {
			media.approve();
		}
		return CruxMediaView.of(cruxMediaRepository.save(media));
	}

	@Transactional(readOnly = true)
	public List<CruxMediaView> pending() {
		return cruxMediaRepository.findByStatusOrderByCreatedAtAsc(MediaStatus.PENDING).stream()
				.map(CruxMediaView::of)
				.toList();
	}

	@Transactional
	public CruxMediaView approve(Long id) {
		CruxMedia media = cruxMediaRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		media.approve();
		return CruxMediaView.of(media);
	}

	@Transactional
	public CruxMediaView reject(Long id) {
		CruxMedia media = cruxMediaRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		media.reject();
		return CruxMediaView.of(media);
	}

	private static boolean isAdmin(Authentication authentication) {
		return authentication.getAuthorities().stream()
				.anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
	}

	private String storePhoto(MultipartFile photo) {
		if (photo == null || photo.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dodaj zdjęcie");
		}
		if (photo.getSize() > MAX_BYTES) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Zdjęcie max 5 MB");
		}
		String contentType = photo.getContentType() == null ? "" : photo.getContentType().toLowerCase(Locale.ROOT);
		if (!ALLOWED_TYPES.contains(contentType)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dozwolone: JPG, PNG, WEBP");
		}
		String extension = extensionFor(contentType);
		String filename = UUID.randomUUID() + extension;
		Path dir = uploadProperties.cruxMediaDir();
		try {
			Files.createDirectories(dir);
			Path target = dir.resolve(filename).normalize();
			if (!target.startsWith(dir.normalize())) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Niepoprawna nazwa pliku");
			}
			photo.transferTo(target);
			return filename;
		} catch (IOException ex) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Nie udało się zapisać zdjęcia");
		}
	}

	private static String extensionFor(String contentType) {
		return switch (contentType) {
			case MediaType.IMAGE_PNG_VALUE -> ".png";
			case "image/webp" -> ".webp";
			default -> ".jpg";
		};
	}
}
