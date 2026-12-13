package pl.gran.gran.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pl.gran.gran.model.CruxMedia;
import pl.gran.gran.model.MediaStatus;

public interface CruxMediaRepository extends JpaRepository<CruxMedia, Long> {

	List<CruxMedia> findByCruxIdAndStatusOrderByCreatedAtDesc(Long cruxId, MediaStatus status);

	List<CruxMedia> findByStatusOrderByCreatedAtAsc(MediaStatus status);
}