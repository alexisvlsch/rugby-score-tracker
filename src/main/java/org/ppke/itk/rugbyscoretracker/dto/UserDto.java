package org.ppke.itk.rugbyscoretracker.dto;

import org.ppke.itk.rugbyscoretracker.domain.AppUser;
import org.ppke.itk.rugbyscoretracker.domain.Role;

import java.util.Comparator;
import java.util.List;

/** The logged-in user as seen by Angular: name, role and favourite teams. Never the password hash. */
public record UserDto(Long id, String username, Role role, List<TeamDto> favoriteTeams) {

    public static UserDto from(AppUser u) {
        List<TeamDto> favorites = u.getFavoriteTeams().stream()
                .map(TeamDto::from)
                .sorted(Comparator.comparing(TeamDto::name))
                .toList();
        return new UserDto(u.getId(), u.getUsername(), u.getRole(), favorites);
    }
}
