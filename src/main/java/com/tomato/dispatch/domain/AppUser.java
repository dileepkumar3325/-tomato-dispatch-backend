package com.tomato.dispatch.domain;
import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name="app_users")
public class AppUser {
 @Id private UUID id = UUID.randomUUID();
 @Column(nullable=false, unique=true) private String email;
 @Column(nullable=false) private String passwordHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role;
 public UUID getId(){return id;} public String getEmail(){return email;}
 public String getPasswordHash(){return passwordHash;} public Role getRole(){return role;}
 public void setEmail(String v){email=v;} public void setPasswordHash(String v){passwordHash=v;}
 public void setRole(Role v){role=v;}
}
