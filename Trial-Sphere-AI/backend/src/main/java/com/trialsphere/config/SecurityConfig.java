package com.trialsphere.config;
import com.trialsphere.security.JwtAuthFilter; import org.springframework.beans.factory.annotation.Value; import org.springframework.context.annotation.*; import org.springframework.http.HttpMethod; import org.springframework.security.authentication.*; import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration; import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity; import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.config.http.SessionCreationPolicy; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.security.web.*; import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; import org.springframework.web.cors.*; import java.util.List;
@Configuration @EnableMethodSecurity
public class SecurityConfig {
    private final JwtAuthFilter jwtAuthFilter;
    public SecurityConfig(JwtAuthFilter jwtAuthFilter){ this.jwtAuthFilter = jwtAuthFilter; }
    @Bean public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf->csrf.disable()).cors(cors->{}).sessionManagement(sm->sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth->auth
                .requestMatchers("/api/auth/**","/actuator/health","/actuator/info","/v3/api-docs/**","/swagger-ui/**","/swagger-ui.html","/h2-console/**").permitAll()
                .requestMatchers(HttpMethod.GET,"/api/public/**").permitAll()
                .requestMatchers("/api/audit/**").hasAnyRole("ADMIN","STUDY_MANAGER","MONITOR")
                .requestMatchers(HttpMethod.POST, "/api/ops/integrations/*/test", "/api/ops/workflows/run").hasAnyRole("ADMIN","STUDY_MANAGER")
                .requestMatchers(HttpMethod.POST, "/api/ops/**").hasAnyRole("ADMIN","STUDY_MANAGER","COORDINATOR","DATA_MANAGER","INVESTIGATOR")
                .requestMatchers(HttpMethod.PUT, "/api/ops/**").hasAnyRole("ADMIN","STUDY_MANAGER","COORDINATOR","DATA_MANAGER","INVESTIGATOR")
                .requestMatchers(HttpMethod.GET, "/api/ops/**").hasAnyRole("ADMIN","STUDY_MANAGER","MONITOR","COORDINATOR","DATA_MANAGER","INVESTIGATOR")
                .requestMatchers(HttpMethod.POST, "/api/platform/**").hasAnyRole("ADMIN","STUDY_MANAGER","COORDINATOR","DATA_MANAGER","INVESTIGATOR")
                .requestMatchers(HttpMethod.PUT, "/api/platform/**").hasAnyRole("ADMIN","STUDY_MANAGER","COORDINATOR","DATA_MANAGER","INVESTIGATOR")
                .requestMatchers(HttpMethod.GET, "/api/platform/**").hasAnyRole("ADMIN","STUDY_MANAGER","MONITOR","COORDINATOR","DATA_MANAGER","INVESTIGATOR")
                .requestMatchers(HttpMethod.DELETE, "/api/**").hasAnyRole("ADMIN","STUDY_MANAGER")
                .anyRequest().authenticated())
            .exceptionHandling(ex->ex.authenticationEntryPoint((req,res,e)->{res.setStatus(401); res.setContentType("application/json"); res.getWriter().write("{\"message\":\"Authentication required\"}");}))
            .headers(h->h.frameOptions(f->f.sameOrigin()))
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
    @Bean public PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder(); }
    @Bean public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception { return config.getAuthenticationManager(); }
    @Bean public CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origins}") String origins){
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(origins.split(",")));
        config.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization","Content-Type"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config); return source;
    }
}
