package com.stayconnect.api.security;

import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

/** A login account. An ADMIN is limited to one hotel; a USER to the customer with their username. */
public class AccountUser extends User {

    private final Role role;
    private final Long hotelId;

    /** @param hotelId the hotel an ADMIN manages, otherwise null */
    public AccountUser(String username, String passwordHash, Role role, Long hotelId) {
        super(username, passwordHash, List.of(new SimpleGrantedAuthority(JwtService.ROLE_PREFIX + role)));
        this.role = role;
        this.hotelId = hotelId;
    }

    public Role getRole() {
        return role;
    }

    public Long getHotelId() {
        return hotelId;
    }
}
