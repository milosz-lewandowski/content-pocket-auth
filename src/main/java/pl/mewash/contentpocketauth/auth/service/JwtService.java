package pl.mewash.contentpocketauth.auth.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pl.mewash.contentpocketauth.auth.model.User;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    @Value("${auth.jwt.secret:}")
    private String base64Secret;

    @Value("${auth.jwt.ttl-seconds:3600}")
    private long ttlSeconds;

    private SecretKey key;
    private final MacAlgorithm alg = Jwts.SIG.HS256;

    @PostConstruct
    void init() {
        if (base64Secret != null && !base64Secret.isBlank()) {
            byte[] bytes = Base64.getDecoder().decode(base64Secret);
            this.key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(bytes);
        } else {
            this.key = alg.key().build();
        }
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
            .subject(user.getUsername())
            .claim("roles", List.of(user.getRole().name()))
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(ttlSeconds)))
            .signWith(key, alg)
            .compact();
    }

    public String extractSubject(String token) {
        var claims = Jwts.parser()
            .verifyWith(key).build()
            .parseSignedClaims(token)
            .getPayload();
        return claims.getSubject();
    }

    public boolean isValid(String token) {
        try {
            Jwts.parser()
                .verifyWith(key).build()
                .parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<String> extractRoles(String token) {
        var claims = Jwts.parser()
            .verifyWith(key).build()
            .parseSignedClaims(token)
            .getPayload();
        Object roles = claims.get("roles");
        if (roles instanceof List<?> list) {
            return list.stream().map(Object::toString).toList();
        }
        return List.of();
    }
}
