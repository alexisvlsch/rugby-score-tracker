package org.ppke.itk.rugbyscoretracker.repository;

import org.ppke.itk.rugbyscoretracker.domain.Competition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompetitionRepository extends JpaRepository<Competition, Long> {
}
