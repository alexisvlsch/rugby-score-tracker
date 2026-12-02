package org.ppke.itk.rugbyscoretracker.dto;

import org.ppke.itk.rugbyscoretracker.domain.BonusRule;
import org.ppke.itk.rugbyscoretracker.domain.Competition;

public record CompetitionDto(Long id, String name, String season, BonusRule bonusRule) {

    public static CompetitionDto from(Competition c) {
        return new CompetitionDto(c.getId(), c.getName(), c.getSeason(), c.getBonusRule());
    }
}
