package org.ppke.itk.rugbyscoretracker.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "team")
@Getter
@Setter
@NoArgsConstructor
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "short_name", nullable = false, length = 30)
    private String shortName;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String stadium;

    /** PNG bytes, served by GET /api/teams/{id}/logo. Null when no logo was uploaded. */
    private byte[] logo;
}
