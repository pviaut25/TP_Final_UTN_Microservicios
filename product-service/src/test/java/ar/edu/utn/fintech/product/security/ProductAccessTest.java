package ar.edu.utn.fintech.product.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ProductAccessTest {
    private final ProductAccess access = new ProductAccess();
    @Test void adminCanReadAnyCustomer() {
        var admin = new UsernamePasswordAuthenticationToken("admin", "", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        assertTrue(access.canRead(admin, 999L));
    }
    @Test void userCanOnlyReadOwnCustomer() {
        var jwt = Jwt.withTokenValue("test").header("alg", "HS256").subject("user")
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(3600))
                .claim("customerId", 1).build();
        var user = new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_USER")));
        assertTrue(access.canRead(user, 1L));
        assertFalse(access.canRead(user, 2L));
    }
    @Test void userWithoutCustomerIsDenied() {
        var jwt = Jwt.withTokenValue("test").header("alg", "HS256").subject("user")
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(3600)).build();
        var user = new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_USER")));
        assertFalse(access.canRead(user, 1L));
    }
}
