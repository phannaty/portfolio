package com.phannaty.portfolio.service;

import com.phannaty.portfolio.repository.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security calls this when it needs to load a user by username.
 *
 * UserDetailsService is a Spring Security interface with one method:
 *   loadUserByUsername(String username) → UserDetails
 *
 * Laravel equivalent: the User model retrieved inside Auth::attempt() —
 * Laravel finds the user by email/username automatically; in Spring Boot
 * you wire this manually by implementing UserDetailsService.
 */
@Service
@RequiredArgsConstructor
public class AdminUserDetailsService implements UserDetailsService {

    private final AdminUserRepository adminUserRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return adminUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}
