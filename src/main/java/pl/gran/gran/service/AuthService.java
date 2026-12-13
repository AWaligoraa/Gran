package pl.gran.gran.service;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pl.gran.gran.dto.RegisterRequest;
import pl.gran.gran.model.AppUser;
import pl.gran.gran.model.Role;
import pl.gran.gran.repository.AppUserRepository;

@Service
public class AuthService {

	private final AppUserRepository appUserRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
		this.appUserRepository = appUserRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public Map<String, String> me(Authentication authentication) {
		if (authentication == null
				|| !authentication.isAuthenticated()
				|| authentication instanceof AnonymousAuthenticationToken) {
			return Map.of("authenticated", "false");
		}
		String role = authentication.getAuthorities().stream()
				.findFirst()
				.map(a -> a.getAuthority().replace("ROLE_", ""))
				.orElse("USER");
		return Map.of(
				"authenticated", "true",
				"email", authentication.getName(),
				"role", role);
	}

	@Transactional
	public Map<String, String> register(RegisterRequest request) {
		String email = request.email().trim().toLowerCase();
		if (appUserRepository.existsByEmailIgnoreCase(email)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ten e-mail jest już zajęty");
		}
		appUserRepository.save(new AppUser(email, passwordEncoder.encode(request.password()), Role.USER));
		return Map.of("email", email, "role", Role.USER.name());
	}
}
