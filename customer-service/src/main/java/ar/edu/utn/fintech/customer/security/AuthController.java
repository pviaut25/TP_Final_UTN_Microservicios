package ar.edu.utn.fintech.customer.security;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final AppUserRepository repository;
    private final JwtEncoder encoder;
    private final long expirationMinutes;

    public AuthController(AuthenticationManager authenticationManager, AppUserRepository repository,
            JwtEncoder encoder, @Value("${app.jwt.expiration-minutes:60}") long expirationMinutes) {
        this.authenticationManager = authenticationManager;
        this.repository = repository;
        this.encoder = encoder;
        this.expirationMinutes = expirationMinutes;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (BadCredentialsException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }
        AppUser user = repository.findByUsername(request.username())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Instant now = Instant.now();

        JwtClaimsSet.Builder claimsBuilder = JwtClaimsSet.builder()
                .issuer("utn-fintech-customer-service")
                .subject(user.getUsername())
                .issuedAt(now)
                .expiresAt(now.plus(expirationMinutes, ChronoUnit.MINUTES))
                .claim("role", user.getRole().name());

        if (user.getCustomerId() != null) {
            claimsBuilder.claim("customerId", user.getCustomerId());
        }
        JwtClaimsSet claims = claimsBuilder.build();

        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return new TokenResponse(encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue(),
                "Bearer", expirationMinutes * 60);
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) { }
    public record TokenResponse(String accessToken, String tokenType, long expiresIn) { }
}
