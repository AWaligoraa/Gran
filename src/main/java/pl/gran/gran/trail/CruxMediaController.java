package pl.gran.gran.trail;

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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import pl.gran.gran.config.UploadProperties;

@RestController
public class CruxMediaController {

	private static final long MAX_BYTES = 5 * 1024 * 1024;
	private static final Set<String> ALLOWED_TYPES = Set.of(
			MediaType.IMAGE_JPEG_VALUE,
			MediaType.IMAGE_PNG_VALUE,
			"image/webp");

	private final CruxRepository cruxRepository;
	private final CruxMediaRepository cruxMediaRepository;
	private final UploadProperties uploadProperties;

	public CruxMediaController(
			CruxRepository cruxRepository,
			CruxMediaRepository cruxMediaRepository,
			UploadProperties uploadProperties) {
		this.cruxRepository = cruxRepository;
		this.cruxMediaRepository = cruxMediaRepository;
		this.uploadProperties = uploadProperties;
	}

	@GetMapping("/api/cruxes/{cruxId}/media")
	@Transactional(readOnly = true)
	public List<CruxMediaView> approved(@PathVariable Long cruxId) {
		if (!cruxRepository.existsById(cruxId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
		return cruxMediaRepository
				.findByCruxIdAndStatusOrderByCreatedAtDesc(cruxId, MediaStatus.APPROVED)
				.stream()
				.map(CruxMediaView::of)
				.toList();
	}

	@PostMapping(path = "/api/cruxes/{cruxId}/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	@Transactional
	public CruxMediaView submit(
			@PathVariable Long cruxId,
			@RequestParam(value = "photo", required = false) MultipartFile photo,
			@RequestParam(value = "caption", required = false) String caption,
			@RequestParam(value = "youtubeId", required = false) String youtubeId,
			@RequestParam(value = "youtubeStart", required = false) Integer youtubeStart,
			@RequestParam(value = "youtubeEnd", required = false) Integer youtubeEnd,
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

	private static boolean isAdmin(Authentication authentication) {
		return authentication.getAuthorities().stream()
				.anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
	}

	@GetMapping("/api/admin/crux-media/pending")
	@Transactional(readOnly = true)
	public List<CruxMediaView> pending() {
		return cruxMediaRepository.findByStatusOrderByCreatedAtAsc(MediaStatus.PENDING).stream()
				.map(CruxMediaView::of)
				.toList();
	}

	@PostMapping("/api/admin/crux-media/{id}/approve")
	@Transactional
	public CruxMediaView approve(@PathVariable Long id) {
		CruxMedia media = cruxMediaRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		media.approve();
		return CruxMediaView.of(media);
	}

	@PostMapping("/api/admin/crux-media/{id}/reject")
	@Transactional
	public CruxMediaView reject(@PathVariable Long id) {
		CruxMedia media = cruxMediaRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		media.reject();
		return CruxMediaView.of(media);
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
