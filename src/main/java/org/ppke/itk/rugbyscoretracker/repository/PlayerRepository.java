package org.ppke.itk.rugbyscoretracker.repository;

import org.ppke.itk.rugbyscoretracker.domain.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    List<Player> findByTeamIdOrderByShirtNumber(Long teamId);
}
