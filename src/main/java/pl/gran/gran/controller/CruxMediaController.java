package pl.gran.gran.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import pl.gran.gran.dto.CruxMediaView;
import pl.gran.gran.service.CruxMediaService;

@RestController
public class CruxMediaController {

	private final CruxMediaService cruxMediaService;

	public CruxMediaController(CruxMediaService cruxMediaService) {
		this.cruxMediaService = cruxMediaService;
	}

	@GetMapping("/api/cruxes/{cruxId}/media")
	public List<CruxMediaView> approved(@PathVariable Long cruxId) {
		return cruxMediaService.approved(cruxId);
	}

	@PostMapping(path = "/api/cruxes/{cruxId}/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public CruxMediaView submit(
			@PathVariable Long cruxId,
			@RequestParam(value = "photo", required = false) MultipartFile photo,
			@RequestParam(value = "caption", required = false) String caption,
			@RequestParam(value = "youtubeId", required = false) String youtubeId,
			@RequestParam(value = "youtubeStart", required = false) Integer youtubeStart,
			@RequestParam(value = "youtubeEnd", required = false) Integer youtubeEnd,
			Authentication authentication) {
		return cruxMediaService.submit(
				cruxId, photo, caption, youtubeId, youtubeStart, youtubeEnd, authentication);
	}

	@GetMapping("/api/admin/crux-media/pending")
	public List<CruxMediaView> pending() {
		return cruxMediaService.pending();
	}

	@PostMapping("/api/admin/crux-media/{id}/approve")
	public CruxMediaView approve(@PathVariable Long id) {
		return cruxMediaService.approve(id);
	}

	@PostMapping("/api/admin/crux-media/{id}/reject")
	public CruxMediaView reject(@PathVariable Long id) {
		return cruxMediaService.reject(id);
	}
}
