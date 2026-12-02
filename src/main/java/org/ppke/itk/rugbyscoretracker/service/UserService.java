package org.ppke.itk.rugbyscoretracker.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ppke.itk.rugbyscoretracker.domain.AppUser;
import org.ppke.itk.rugbyscoretracker.domain.Role;
import org.ppke.itk.rugbyscoretracker.domain.Team;
import org.ppke.itk.rugbyscoretracker.dto.MatchDto;
import org.ppke.itk.rugbyscoretracker.dto.RegisterRequest;
import org.ppke.itk.rugbyscoretracker.dto.UserDto;
import org.ppke.itk.rugbyscoretracker.exception.ConflictException;
import org.ppke.itk.rugbyscoretracker.exception.NotFoundException;
import org.ppke.itk.rugbyscoretracker.repository.AppUserRepository;
import org.ppke.itk.rugbyscoretracker.repository.MatchRepository;
import org.ppke.itk.rugbyscoretracker.repository.TeamRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Registration, current user and favourite teams. */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final AppUserRepository userRepository;
    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;
    private final PasswordEncoder passwordEncoder;

    /** New accounts are always USER: an ADMIN can only come from the database (Flyway). */
    @Transactional
    public UserDto register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username '" + request.username() + "' is already taken");
        }
        AppUser user = new AppUser();
        user.setUsername(request.username());
        user.setPasswordHash(passwordEncoder.encode(request.password()));   // store the BCrypt hash, never the password
        user.setRole(Role.USER);
        AppUser saved = userRepository.save(user);
        log.info("New user registered: {}", saved.getUsername());
        return UserDto.from(saved);
    }

    @Transactional(readOnly = true)
    public UserDto me(String username) {
        return UserDto.from(getUser(username));
    }

    @Transactional
    public UserDto addFavorite(String username, Long teamId) {
        AppUser user = getUser(username);
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team " + teamId + " not found"));
        user.getFavoriteTeams().add(team);   // a Set: adding twice changes nothing
        log.info("{} follows {}", username, team.getName());
        return UserDto.from(user);
    }

    @Transactional
    public UserDto removeFavorite(String username, Long teamId) {
        AppUser user = getUser(username);
        user.getFavoriteTeams().removeIf(team -> team.getId().equals(teamId));
        log.info("{} unfollows team {}", username, teamId);
        return UserDto.from(user);
    }

    /** "My matches": every match of the user's favourite teams, newest first. */
    @Transactional(readOnly = true)
    public List<MatchDto> myMatches(String username) {
        AppUser user = getUser(username);
        if (user.getFavoriteTeams().isEmpty()) {
            return List.of();
        }
        return matchRepository.findByAnyTeam(user.getFavoriteTeams()).stream()
                .map(MatchDto::from)
                .toList();
    }

    private AppUser getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User " + username + " not found"));
    }
}
