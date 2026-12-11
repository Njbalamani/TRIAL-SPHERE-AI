package com.trialsphere.dto;
import jakarta.validation.constraints.*; import java.util.Set;
public record RegisterRequest(@Email @NotBlank String email, @NotBlank @Size(min=6) String password, @NotBlank String fullName, String organizationName, Set<String> roles) {}
