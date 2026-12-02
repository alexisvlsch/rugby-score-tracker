package org.ppke.itk.rugbyscoretracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of POST /api/teams and PUT /api/teams/{id} (ADMIN only). */
public record TeamRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 30) String shortName,
        @Size(max = 100) String city,
        @Size(max = 100) String stadium) {
}
