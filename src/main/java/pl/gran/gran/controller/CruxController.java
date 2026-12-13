package pl.gran.gran.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import pl.gran.gran.dto.NewCrux;
import pl.gran.gran.model.Crux;
import pl.gran.gran.service.CruxService;

@RestController
public class CruxController {

	private final CruxService cruxService;

	public CruxController(CruxService cruxService) {
		this.cruxService = cruxService;
	}

	@GetMapping("/api/cruxes/{cruxId}")
	public Crux findById(@PathVariable Long cruxId) {
		return cruxService.findById(cruxId);
	}

	@PostMapping("/api/trails/{trailId}/cruxes")
	@ResponseStatus(HttpStatus.CREATED)
	public Crux create(@PathVariable Long trailId, @Valid @RequestBody NewCrux request) {
		return cruxService.create(trailId, request);
	}

	@PutMapping("/api/cruxes/{cruxId}")
	public Crux update(@PathVariable Long cruxId, @Valid @RequestBody NewCrux request) {
		return cruxService.update(cruxId, request);
	}

	@DeleteMapping("/api/cruxes/{cruxId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long cruxId) {
		cruxService.delete(cruxId);
	}
}
