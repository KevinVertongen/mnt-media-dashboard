package be.mnt.mediadashboard.application.mediahistory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayedMediaRepository extends JpaRepository<PlayedMedia, String> {

    List<PlayedMedia> findAllByOrderByLastOpenedDesc();
}
