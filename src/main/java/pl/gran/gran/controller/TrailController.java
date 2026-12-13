package pl.gran.gran.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import pl.gran.gran.dto.NewTrail;
import pl.gran.gran.dto.TrailDetails;
import pl.gran.gran.model.Trail;
import pl.gran.gran.service.TrailService;

@RestController
public class TrailController {

	private final TrailService trailService;

	public TrailController(TrailService trailService) {
		this.trailService = trailService;
	}

	@GetMapping("/api/trails")
	public List<Trail> findAll(
			@RequestParam(required = false) Double maxDistance,
			@RequestParam(required = false) Double maxTechnical,
			@RequestParam(required = false) Double maxExposure,
			@RequestParam(required = false) Double maxCondition,
			@RequestParam(required = false) Double minDistance,
			@RequestParam(required = false) Double minTechnical,
			@RequestParam(required = false) Double minExposure,
			@RequestParam(required = false) Double minCondition) {
		return trailService.findAll(
				minDistance,
				maxDistance,
				minTechnical,
				maxTechnical,
				minExposure,
				maxExposure,
				minCondition,
				maxCondition);
	}

	@PostMapping("/api/trails")
	@ResponseStatus(HttpStatus.CREATED)
	public Trail create(@Valid @RequestBody NewTrail request) {
		return trailService.create(request);
	}

	@PutMapping("/api/trails/{id}")
	public Trail update(@PathVariable Long id, @Valid @RequestBody NewTrail request) {
		return trailService.update(id, request);
	}

	@DeleteMapping("/api/trails/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		trailService.delete(id);
	}

	@GetMapping("/api/trails/{id}")
	public TrailDetails findById(@PathVariable Long id) {
		return trailService.findById(id);
	}
}
