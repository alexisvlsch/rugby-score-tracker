package org.ppke.itk.rugbyscoretracker.controller;

import lombok.RequiredArgsConstructor;
import org.ppke.itk.rugbyscoretracker.dto.MatchDto;
import org.ppke.itk.rugbyscoretracker.dto.TeamDto;
import org.ppke.itk.rugbyscoretracker.dto.UserDto;
import org.ppke.itk.rugbyscoretracker.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints about the logged-in user ("me"). Each user only sees and changes his own data:
 * the username comes from the credentials, never from the URL.
 */
@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/favorites")
    public List<TeamDto> favorites(Authentication authentication) {
        return userService.me(authentication.getName()).favoriteTeams();
    }

    @PostMapping("/favorites/{teamId}")
    public UserDto addFavorite(@PathVariable Long teamId, Authentication authentication) {
        return userService.addFavorite(authentication.getName(), teamId);
    }

    @DeleteMapping("/favorites/{teamId}")
    public UserDto removeFavorite(@PathVariable Long teamId, Authentication authentication) {
        return userService.removeFavorite(authentication.getName(), teamId);
    }

    @GetMapping("/matches")
    public List<MatchDto> myMatches(Authentication authentication) {
        return userService.myMatches(authentication.getName());
    }
}
