package org.ppke.itk.rugbyscoretracker.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ppke.itk.rugbyscoretracker.dto.RegisterRequest;
import org.ppke.itk.rugbyscoretracker.dto.UserDto;
import org.ppke.itk.rugbyscoretracker.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /** Public: create a USER account. */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    /**
     * Who am I? Angular calls this right after login to check the credentials and get the role.
     * Spring Security fills "authentication" with the user it has just authenticated.
     */
    @GetMapping("/me")
    public UserDto me(Authentication authentication) {
        return userService.me(authentication.getName());
    }
}
