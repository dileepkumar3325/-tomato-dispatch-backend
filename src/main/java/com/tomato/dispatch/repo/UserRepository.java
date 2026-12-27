package com.tomato.dispatch.repo;
import com.tomato.dispatch.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface UserRepository extends JpaRepository<AppUser,UUID> { Optional<AppUser> findByEmail(String email); }
