package com.trialsphere.dto;
import java.util.Set;
public record AuthResponse(String token, Long id, String email, String fullName, String organizationName, Long organizationId, Set<String> roles) {}
