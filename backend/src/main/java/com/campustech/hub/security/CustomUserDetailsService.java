package com.campustech.hub.security;

import com.campustech.hub.model.User;
import com.campustech.hub.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Connects Spring Security with the application users.
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    // Injects UserRepository to search for users in the database.
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Finds a user by email and returns their authentication details.
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Finds the user by email or throws an exception if not found.
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found !!"));

        // Converts the user into UserDetails with email, password hash and role.
        return org.springframework.security.core.userdetails.User.builder()// Creates a Spring Security user.
                .username(user.getEmail())	// Uses the email as the username.
                .password(user.getPasswordHash())	// Uses the stored password hash.
                .roles(user.getRole().name())	// Assigns the user's role.
                .build();
    }	// Builds the UserDetails object.
}
