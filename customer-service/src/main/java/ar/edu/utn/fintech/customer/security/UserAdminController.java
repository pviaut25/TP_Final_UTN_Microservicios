package ar.edu.utn.fintech.customer.security;

import jakarta.validation.Valid;
import ar.edu.utn.fintech.customer.repository.CustomerRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/admin/users")
public class UserAdminController {
    private final AppUserRepository repository;
    private final PasswordEncoder encoder;
    private final CustomerRepository customers;

    public UserAdminController(AppUserRepository repository, PasswordEncoder encoder, CustomerRepository customers) {
        this.repository = repository;
        this.encoder = encoder;
        this.customers = customers;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        if (request.role() == Role.USER && (request.customerId() == null || request.customerId() <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "USER requiere customerId válido");
        }
        if (request.role() == Role.USER && !customers.existsById(request.customerId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cliente asociado no existe");
        }
        if (request.role() == Role.ADMIN && request.customerId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ADMIN no debe asociarse a customerId");
        }
        if (repository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe");
        }
        AppUser user = repository.save(new AppUser(request.username(), encoder.encode(request.password()), request.role(), request.customerId()));
        return new UserResponse(user.getId(), user.getUsername(), user.getRole());
    }

    public record CreateUserRequest(@NotBlank @Size(max = 80) String username,
                                    @NotBlank @Size(min = 12) String password, @NotNull Role role, Long customerId) { }
    public record UserResponse(Long id, String username, Role role) { }
}
