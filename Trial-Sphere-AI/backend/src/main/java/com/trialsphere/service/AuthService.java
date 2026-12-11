package com.trialsphere.service;
import com.trialsphere.domain.*; import com.trialsphere.dto.*; import com.trialsphere.exception.BadRequestException; import com.trialsphere.repository.*; import com.trialsphere.security.JwtService; import org.springframework.security.authentication.*; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.util.*; import java.util.stream.Collectors;
@Service
public class AuthService {
    private final UserRepository userRepository; private final RoleRepository roleRepository; private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager; private final JwtService jwtService; private final AuditService audit;
    private final ResearchOrganizationRepository orgRepository;
    public AuthService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService, AuditService audit, ResearchOrganizationRepository orgRepository){
        this.userRepository=userRepository; this.roleRepository=roleRepository; this.passwordEncoder=passwordEncoder; this.authenticationManager=authenticationManager; this.jwtService=jwtService; this.audit=audit; this.orgRepository=orgRepository;
    }
    @Transactional
    public AuthResponse register(RegisterRequest req){
        if (userRepository.existsByEmail(req.email())) throw new BadRequestException("Email already registered");
        Set<Role> roles = resolveRoles(req.roles());
        ResearchOrganization org = null;
        if (req.organizationName()!=null && !req.organizationName().isBlank()) {
            org = orgRepository.findAll().stream().filter(o->o.getName()!=null && o.getName().equalsIgnoreCase(req.organizationName().trim())).findFirst().orElse(null);
            if (org == null) {
                org = orgRepository.save(ResearchOrganization.builder().name(req.organizationName().trim()).type("RESEARCH_ORG").status("ACTIVE").build());
            }
        }
        User user = User.builder().email(req.email().toLowerCase()).passwordHash(passwordEncoder.encode(req.password()))
                .fullName(req.fullName()).organizationName(req.organizationName()).organization(org).roles(roles).enabled(true).build();
        userRepository.save(user);
        audit.log("REGISTER","User", String.valueOf(user.getId()), "User registered");
        return toResponse(user, token(user));
    }
    public AuthResponse login(LoginRequest req){
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.email().toLowerCase(), req.password()));
        User user = userRepository.findByEmail(req.email().toLowerCase()).orElseThrow(() -> new BadRequestException("Invalid credentials"));
        audit.log("LOGIN","User", String.valueOf(user.getId()), "User logged in");
        return toResponse(user, token(user));
    }
    public User getByEmail(String email){ return userRepository.findByEmail(email).orElseThrow(() -> new BadRequestException("User not found")); }
    private String token(User user){
        Map<String,Object> claims = new HashMap<>();
        claims.put("roles", user.getRoles().stream().map(r->r.getName().name()).toList());
        claims.put("name", user.getFullName());
        if (user.getOrganization()!=null) claims.put("orgId", user.getOrganization().getId());
        return jwtService.generate(user.getEmail(), claims);
    }
    private Set<Role> resolveRoles(Set<String> names){
        if (names==null || names.isEmpty()) return Set.of(roleRepository.findByName(RoleName.COORDINATOR).orElseThrow());
        Set<Role> out = new HashSet<>();
        for (String n : names) {
            try { out.add(roleRepository.findByName(RoleName.valueOf(n.toUpperCase())).orElseThrow()); }
            catch (Exception e) { throw new BadRequestException("Invalid role: "+n); }
        }
        return out;
    }
    private AuthResponse toResponse(User u, String token){
        Long orgId = u.getOrganization()==null?null:u.getOrganization().getId();
        return new AuthResponse(token, u.getId(), u.getEmail(), u.getFullName(), u.getOrganizationName(), orgId, u.getRoles().stream().map(r->r.getName().name()).collect(Collectors.toSet()));
    }
}
