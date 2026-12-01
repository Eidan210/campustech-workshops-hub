package com.campustech.hub.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Connects Spring Security with the application users.
@Service
public class CustomUserDetailsService implements UserDetailsService {

    // Finds a user by email and returns their authentication details.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return null;
    }
}
