package org.ppke.itk.rugbyscoretracker.repository;

import org.ppke.itk.rugbyscoretracker.domain.Team;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, Long> {

    boolean existsByName(String name);
}
