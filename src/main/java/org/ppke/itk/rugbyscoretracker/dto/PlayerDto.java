package org.ppke.itk.rugbyscoretracker.dto;

import org.ppke.itk.rugbyscoretracker.domain.Player;

/** A player of a team's roster. */
public record PlayerDto(Long id, String firstName, String lastName, String position, String nationality) {

    public static PlayerDto from(Player p) {
        return new PlayerDto(p.getId(), p.getFirstName(), p.getLastName(), p.getPosition(), p.getNationality());
    }
}
