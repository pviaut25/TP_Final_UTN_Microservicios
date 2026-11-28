package ar.edu.utn.fintech.product.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component("productAccess")
public class ProductAccess {
    public boolean canRead(Authentication authentication, Long customerId) {
        if (authentication == null || !authentication.isAuthenticated() || customerId == null) return false;
        if (authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()))) return true;
        if (!(authentication instanceof JwtAuthenticationToken jwt)) return false;
        if (authentication.getAuthorities().stream().noneMatch(a -> "ROLE_USER".equals(a.getAuthority()))) return false;
        Object claim = jwt.getToken().getClaims().get("customerId");
        return claim instanceof Number number && number.longValue() == customerId.longValue();
    }
}
