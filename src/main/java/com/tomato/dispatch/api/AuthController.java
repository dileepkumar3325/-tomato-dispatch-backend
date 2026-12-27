package com.tomato.dispatch.api;
import com.tomato.dispatch.domain.Role;import com.tomato.dispatch.service.AuthService;
import jakarta.validation.constraints.*;import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final AuthService auth;public AuthController(AuthService a){auth=a;}
 public record Register(@Email String email,@Size(min=8) String password,Role role){}
 public record Login(@Email String email,@NotBlank String password){}
 @PostMapping("/register") Map<String,String> register(@RequestBody Register r){return Map.of("token",auth.register(r.email(),r.password(),r.role()));}
 @PostMapping("/login") Map<String,String> login(@RequestBody Login r){return Map.of("token",auth.login(r.email(),r.password()));}
}
