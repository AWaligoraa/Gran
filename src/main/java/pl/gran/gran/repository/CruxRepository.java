package pl.gran.gran.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pl.gran.gran.model.Crux;

public interface CruxRepository extends JpaRepository<Crux, Long> {

	List<Crux> findByTrailIdOrderByPositionAsc(Long trailId);

	void deleteByTrailId(Long trailId);

}
