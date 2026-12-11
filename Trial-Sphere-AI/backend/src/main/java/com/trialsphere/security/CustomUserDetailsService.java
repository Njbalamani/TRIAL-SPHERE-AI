package com.trialsphere.security;
import com.trialsphere.repository.UserRepository; import org.springframework.security.core.authority.SimpleGrantedAuthority; import org.springframework.security.core.userdetails.*; import org.springframework.stereotype.Service;
@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    public CustomUserDetailsService(UserRepository userRepository){ this.userRepository = userRepository; }
    @Override public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = userRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        var authorities = user.getRoles().stream().map(r -> new SimpleGrantedAuthority("ROLE_"+r.getName().name())).toList();
        return new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPasswordHash(), user.isEnabled(), true,true,true, authorities);
    }
}
