package ar.edu.utn.fintech.customer.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BootstrapAdmin {
    @Bean
    CommandLineRunner seedAdmin(AppUserRepository repository, PasswordEncoder encoder,
            @Value("${app.bootstrap-admin.username}") String username,
            @Value("${app.bootstrap-admin.password}") String password) {
        return args -> {
            if (password.isBlank() || password.startsWith("CAMBIAR_")) {
                throw new IllegalStateException("Definir ADMIN_PASSWORD segura antes de iniciar");
            }
            if (!repository.existsByUsername(username)) {
                repository.save(new AppUser(username, encoder.encode(password), Role.ADMIN));
            }
        };
    }
}
