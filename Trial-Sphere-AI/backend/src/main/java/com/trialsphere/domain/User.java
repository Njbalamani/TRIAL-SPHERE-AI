package com.trialsphere.domain;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.*;
@Entity @Table(name="users") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique=true, nullable=false) private String email;
    @Column(nullable=false) private String passwordHash;
    @Column(nullable=false) private String fullName;
    private String organizationName;
    @ManyToOne @JoinColumn(name="organization_id") private ResearchOrganization organization;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name="user_roles", joinColumns=@JoinColumn(name="user_id"), inverseJoinColumns=@JoinColumn(name="role_id"))
    @Builder.Default private Set<Role> roles = new HashSet<>();
    @Builder.Default private boolean enabled = true;
    @Builder.Default private Instant createdAt = Instant.now();
}
