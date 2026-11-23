package ar.edu.utn.fintech.customer.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.cloud.config.enabled=false", "eureka.client.enabled=false"})
@Transactional
class AuthControllerTest {
    @Autowired AppUserRepository users;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired AuthenticationManager authenticationManager;
    @Autowired JwtEncoder encoder;
    @Autowired JwtDecoder decoder;

    @Test
    void createsAndVerifiesJwtWithRole() {
        users.saveAndFlush(new AppUser("usuariojwt", passwordEncoder.encode("pass123456"), Role.USER));
        var controller = new AuthController(authenticationManager, users, encoder, 60);
        var result = controller.login(new AuthController.LoginRequest("usuariojwt", "pass123456"));
        assertEquals("USER", decoder.decode(result.accessToken()).getClaimAsString("role"));
    }
}
