package ar.edu.utn.fintech.customer.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CustomerAccessTest {
    private final CustomerAccess access = new CustomerAccess();

    @Test void adminCanReadAnyCustomer() {
        var admin = new UsernamePasswordAuthenticationToken("admin", "", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        assertTrue(access.canRead(admin, 999L));
    }
    @Test void userCanOnlyReadLinkedCustomer() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256")
                .subject("user").issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(3600))
                .claim("customerId", 12L).build();
        var user = new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_USER")));
        assertTrue(access.canRead(user, 12L));
        assertFalse(access.canRead(user, 13L));
    }
    @Test void userWithoutLinkIsDenied() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256")
                .subject("user").issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(3600)).build();
        var user = new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_USER")));
        assertFalse(access.canRead(user, 12L));
    }
}
