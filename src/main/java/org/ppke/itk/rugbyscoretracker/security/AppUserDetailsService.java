package org.ppke.itk.rugbyscoretracker.security;

import lombok.RequiredArgsConstructor;
import org.ppke.itk.rugbyscoretracker.repository.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Lets Spring Security check Basic Auth credentials against the app_user table. */
@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .map(user -> User.withUsername(user.getUsername())
                        .password(user.getPasswordHash())
                        .roles(user.getRole().name())   // becomes ROLE_USER or ROLE_ADMIN
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Unknown user: " + username));
    }
}
