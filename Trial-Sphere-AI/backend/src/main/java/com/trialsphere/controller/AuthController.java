package com.trialsphere.controller;
import com.trialsphere.dto.*; import com.trialsphere.service.AuthService; import com.trialsphere.repository.UserRepository; import jakarta.validation.Valid; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
import java.util.stream.Collectors;
@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService; private final UserRepository userRepository;
    public AuthController(AuthService authService, UserRepository userRepository){ this.authService = authService; this.userRepository = userRepository; }
    @PostMapping("/register") public AuthResponse register(@Valid @RequestBody RegisterRequest req){ return authService.register(req); }
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest req){ return authService.login(req); }
    @GetMapping("/me") public AuthResponse me(Authentication auth){
        var u = userRepository.findByEmail(auth.getName()).orElseThrow();
        return new AuthResponse(null, u.getId(), u.getEmail(), u.getFullName(), u.getOrganizationName(), u.getOrganization()==null?null:u.getOrganization().getId(), u.getRoles().stream().map(r->r.getName().name()).collect(Collectors.toSet()));
    }
}
