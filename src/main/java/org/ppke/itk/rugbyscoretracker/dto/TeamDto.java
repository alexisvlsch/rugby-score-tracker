package org.ppke.itk.rugbyscoretracker.dto;

import org.ppke.itk.rugbyscoretracker.domain.Team;

/** A team as returned by the API (the logo is served separately by GET /api/teams/{id}/logo). */
public record TeamDto(Long id, String name, String shortName, String city, String stadium) {

    public static TeamDto from(Team t) {
        return new TeamDto(t.getId(), t.getName(), t.getShortName(), t.getCity(), t.getStadium());
    }
}
