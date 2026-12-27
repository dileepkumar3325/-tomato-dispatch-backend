package com.tomato.dispatch.security;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.time.Instant;
@Service
public class JwtService {
 private final SecretKey key; private final long ttl;
 public JwtService(@Value("${app.jwt-secret}") String secret,@Value("${app.jwt-ttl-minutes}") long ttl){
  this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); this.ttl=ttl;
 }
 public String issue(String userId,String role){
  Instant now=Instant.now();
  return Jwts.builder().subject(userId).claim("role",role).issuedAt(Date.from(now))
   .expiration(Date.from(now.plusSeconds(ttl*60))).signWith(key).compact();
 }
 public Claims parse(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();}
}
