package com.stayconnect.api.security;

import com.stayconnect.api.config.AppProperties;
import com.stayconnect.api.dto.response.TokenResponse;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Issues signed access tokens for authenticated users. */
@Service
public class JwtService {

    private static final Logger LOGGER = LoggerFactory.getLogger(JwtService.class);

    static final String ROLES_CLAIM = "roles";
    static final String ROLE_PREFIX = "ROLE_";
    static final String HOTEL_ID_CLAIM = "hotelId";

    private final JwtEncoder jwtEncoder;
    private final AppProperties properties;

    public JwtService(JwtEncoder jwtEncoder, AppProperties properties) {
        this.jwtEncoder = jwtEncoder;
        this.properties = properties;
    }

    public TokenResponse issueToken(Authentication authentication) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(properties.jwt().expiration());
        AccountUser user = (AccountUser) authentication.getPrincipal();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .subject(user.getUsername())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim(ROLES_CLAIM, List.of(user.getRole().name()));
        if (user.getHotelId() != null) {
            claims.claim(HOTEL_ID_CLAIM, user.getHotelId());
        }
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
        LOGGER.info("Access token issued: expiresAt={}", expiresAt);
        return new TokenResponse(token, "Bearer", expiresAt, user.getRole().name());
    }
}
