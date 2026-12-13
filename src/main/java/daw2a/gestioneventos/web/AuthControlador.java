package daw2a.gestioneventos.web;

import daw2a.gestioneventos.dto.LoginRequest;
import daw2a.gestioneventos.dto.LoginResponse;
import daw2a.gestioneventos.dto.RegisterRequest;
import daw2a.gestioneventos.dto.UsuarioDTO;
import daw2a.gestioneventos.security.JwtUtil;
import daw2a.gestioneventos.servicio.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/auth")
public class AuthControlador {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthControlador(AuthService authService, JwtUtil jwtUtil) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<UsuarioDTO> register(@Valid @RequestBody RegisterRequest request) {
        UsuarioDTO creado = authService.register(request);
        return ResponseEntity.created(URI.create("/auth/me")).body(creado);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse respuesta = authService.login(request);
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioDTO> me(@RequestHeader("Authorization") String authorization) {
        String token = authorization.substring(7); // quitar "Bearer "
        String username = jwtUtil.extractUsername(token);
        UsuarioDTO usuario = authService.me(username);
        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authorization) {
        String token = authorization.substring(7);
        String jti = jwtUtil.extractJti(token);
        authService.logout(jti);
        return ResponseEntity.noContent().build();
    }
}
