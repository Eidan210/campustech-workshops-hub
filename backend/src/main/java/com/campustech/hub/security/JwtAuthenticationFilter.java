package com.campustech.hub.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Checks JWT tokens in incoming HTTP requests.
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    // Injects the services used to validate tokens and load users.
    public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    // Checks the JWT and authenticates the user for the current request.
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // Gets the Authorization header from the request.
        String authHeader = request.getHeader("Authorization");

        // Checks if the Authorization header is missing or invalid.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {

            // Continues the filter chain without JWT authentication.
            filterChain.doFilter(request, response);

            // Stops the execution of this filter.
            return;
        }
        // Extracts the JWT by removing the Bearer prefix.
        String jwt = authHeader.substring(7);
        // Stores the email extracted from the token.
        String email;

        try {
            // Extracts the user's email from the JWT.
            email = jwtService.extractUsername(jwt);
        }catch (JwtException | IllegalArgumentException e){
            // Continues without authentication if the token is invalid or expired.
            filterChain.doFilter(request, response);
            return;
        }

        // Checks if the email exists and the user is not authenticated yet.
        if (SecurityContextHolder.getContext().getAuthentication() == null && email != null) {
            try {
                // Loads the user's details from the database.
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                // Checks if the JWT is valid for the loaded user.
                if (jwtService.isTokenValid(jwt, userDetails)) {

                    // Creates an authentication object with the user's details and roles.
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities()
                            );

                    // Adds the request details to the authentication object.
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Sets the authenticated user in the security context.
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }

            } catch (UsernameNotFoundException e) {
                // Clears the security context if the user no longer exists.
                SecurityContextHolder.clearContext();
            }
        }
        // Continues the request through the remaining filters.
        filterChain.doFilter(request, response);
    }
}
