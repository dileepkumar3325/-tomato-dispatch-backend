package com.tomato.dispatch.service;
import com.tomato.dispatch.domain.*;import com.tomato.dispatch.repo.UserRepository;import com.tomato.dispatch.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;import org.springframework.stereotype.Service;
@Service
public class AuthService {
 private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthService(UserRepository u,PasswordEncoder e,JwtService j){users=u;encoder=e;jwt=j;}
 public String register(String email,String password,Role role){
  if(users.findByEmail(email).isPresent()) throw new IllegalArgumentException("Email already registered");
  AppUser u=new AppUser();u.setEmail(email);u.setPasswordHash(encoder.encode(password));u.setRole(role);users.save(u);
  return jwt.issue(u.getId().toString(),role.name());
 }
 public String login(String email,String password){
  AppUser u=users.findByEmail(email).orElseThrow(()->new IllegalArgumentException("Invalid credentials"));
  if(!encoder.matches(password,u.getPasswordHash()))throw new IllegalArgumentException("Invalid credentials");
  return jwt.issue(u.getId().toString(),u.getRole().name());
 }
}
