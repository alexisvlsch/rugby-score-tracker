package org.ppke.itk.rugbyscoretracker.repository;

import org.ppke.itk.rugbyscoretracker.domain.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    /** Spring Data builds the SQL from the method name: WHERE team_id = ? ORDER BY position, last_name. */
    List<Player> findByTeamIdOrderByPositionAscLastNameAsc(Long teamId);
}
