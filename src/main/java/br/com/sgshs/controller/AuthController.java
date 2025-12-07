package br.com.sgshs.controller;

import br.com.sgshs.entity.Usuario;
import br.com.sgshs.enums.UserRole;
import br.com.sgshs.repository.UsuarioRepository;
import br.com.sgshs.config.JwtUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public AuthController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/register")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {

        String username = body.get("username");
        String password = body.get("password");
        String roleStr = body.get("role");
        if (usuarioRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }
        UserRole role;
        try {
            role = UserRole.valueOf(roleStr.toUpperCase());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    "Invalid role. Allowed: ADMIN, PROFISSIONAL, PACIENTE"
            );
        }

        Usuario u = Usuario.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(role)
                .build();

        usuarioRepository.save(u);

        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/register/paciente")
    @PreAuthorize("hasAnyRole('PACIENTE', 'ADMIN')")
    public ResponseEntity<?> registerPaciente(@RequestBody Map<String, String> body) {

        String username = body.get("username");
        String password = body.get("password");
        String roleStr = "PACIENTE";
        if (usuarioRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }
        UserRole role;
        try {
            role = UserRole.valueOf(roleStr.toUpperCase());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    "Invalid role. Allowed: PACIENTE"
            );
        }

        Usuario u = Usuario.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(role)
                .build();

        usuarioRepository.save(u);

        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {

        String username = body.get("username");
        String password = body.get("password");

        var opt = usuarioRepository.findByUsername(username);
        if (opt.isEmpty()) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        Usuario u = opt.get();

        if (!passwordEncoder.matches(password, u.getPassword())) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        String token = jwtUtils.generateJwt(u.getUsername(), u.getRole().name());

        return ResponseEntity.ok(Map.of("token", token));
    }
}
