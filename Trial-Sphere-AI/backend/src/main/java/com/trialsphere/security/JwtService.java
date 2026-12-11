package com.trialsphere.security;
import io.jsonwebtoken.*; import io.jsonwebtoken.security.Keys; import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets; import java.security.Key; import java.util.Date; import java.util.Map;
@Component
public class JwtService {
    private final Key key; private final long expirationMs;
    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-ms}") long expirationMs){
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); this.expirationMs = expirationMs;
    }
    public String generate(String subject, Map<String,Object> claims){
        long now = System.currentTimeMillis();
        return Jwts.builder().subject(subject).claims(claims).issuedAt(new Date(now)).expiration(new Date(now+expirationMs)).signWith(key).compact();
    }
    public Jws<Claims> parse(String token){ return Jwts.parser().verifyWith((javax.crypto.SecretKey)key).build().parseSignedClaims(token); }
    public String getSubject(String token){ return parse(token).getPayload().getSubject(); }
}
