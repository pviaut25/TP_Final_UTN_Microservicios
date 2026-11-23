package ar.edu.utn.fintech.customer.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/** Admin puede consultar cualquier cliente; USER solo el cliente vinculado a su cuenta. */
@Component("customerAccess")
public class CustomerAccess {
    public boolean canRead(Authentication authentication, Long customerId) {
        if (authentication == null || !authentication.isAuthenticated() || customerId == null) return false;
        if (authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()))) return true;
        if (!(authentication instanceof JwtAuthenticationToken token)) return false;
        Object claim = token.getToken().getClaims().get("customerId");
        if (!(claim instanceof Number number)) return false;
        return customerId.longValue() == number.longValue();
    }
}
