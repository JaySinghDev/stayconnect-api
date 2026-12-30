package com.stayconnect.api.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/** Reads the role, username and hotel of the logged-in user from their access token. */
@Component
public class CurrentUser {

    public Role role() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            for (Role role : Role.values()) {
                if (authentication.getAuthorities().stream()
                        .anyMatch(authority -> (JwtService.ROLE_PREFIX + role).equals(authority.getAuthority()))) {
                    return role;
                }
            }
        }
        throw new AccessDeniedException("No known role");
    }

    /** The login name; a USER owns the customer record that carries it. */
    public String username() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            throw new AccessDeniedException("The access token has no username");
        }
        return authentication.getName();
    }

    /** The hotel that an ADMIN manages. Refuses access when missing, so a query never runs without its limit. */
    public Long hotelId() {
        if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken token
                && token.getToken().getClaim(JwtService.HOTEL_ID_CLAIM) instanceof Number id) {
            return id.longValue();
        }
        throw new AccessDeniedException("The access token has no hotel id");
    }
}
