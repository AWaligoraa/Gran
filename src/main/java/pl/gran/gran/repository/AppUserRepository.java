package pl.gran.gran.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pl.gran.gran.model.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

	Optional<AppUser> findByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCase(String email);
}
