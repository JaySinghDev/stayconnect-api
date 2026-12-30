package com.stayconnect.api.security;

import java.util.Map;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Supplies the three hardcoded accounts, one for each role. */
@Service
public class HardcodedUserDetailsService implements UserDetailsService {

    // TODO: temporary hardcoded accounts; remove before deploying to a shared environment.
    private static final String SUPERADMIN_USERNAME = "superadmin";
    private static final String SUPERADMIN_PASSWORD = "SuperAdmin@12345";

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "Admin@12345";
    /** The stay_hotels.id that the hotel manager is limited to. */
    private static final Long ADMIN_HOTEL_ID = 1L;

    private static final String USER_USERNAME = "user";
    private static final String USER_PASSWORD = "User@12345";

    private final Map<String, Account> accounts;

    public HardcodedUserDetailsService(PasswordEncoder passwordEncoder) {
        this.accounts = Map.of(
                SUPERADMIN_USERNAME,
                new Account(passwordEncoder.encode(SUPERADMIN_PASSWORD), Role.SUPERADMIN, null),
                ADMIN_USERNAME,
                new Account(passwordEncoder.encode(ADMIN_PASSWORD), Role.ADMIN, ADMIN_HOTEL_ID),
                USER_USERNAME,
                new Account(passwordEncoder.encode(USER_PASSWORD), Role.USER, null));
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Account account = accounts.get(username);
        if (account == null) {
            throw new UsernameNotFoundException("User not found");
        }
        // A new object each time, because Spring Security clears its password after login.
        return new AccountUser(username, account.passwordHash(), account.role(), account.hotelId());
    }

    private record Account(String passwordHash, Role role, Long hotelId) {
    }
}
