package com.ticketapp.backend.security;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Firebase'in verdiği JWT'yi Spring Security kimliğine çevirir.
 * Giriş yapan herkes ROLE_USER alır; UID'si TICKETPULSE_ADMIN_UID ile eşleşen kullanıcı
 * ayrıca ROLE_ADMIN alır.
 */
@Component
public class FirebaseRoleConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final String adminUid;

    public FirebaseRoleConverter(@Value("${TICKETPULSE_ADMIN_UID:}") String adminUid) {
        this.adminUid = adminUid;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(ROLE_USER));
        if (!adminUid.isBlank() && adminUid.equals(jwt.getSubject())) {
            authorities.add(new SimpleGrantedAuthority(ROLE_ADMIN));
        }
        return new JwtAuthenticationToken(jwt, authorities, jwt.getSubject());
    }
}
