package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Rol;
import daw2a.gestioneventos.dominio.Usuario;
import daw2a.gestioneventos.dto.LoginRequest;
import daw2a.gestioneventos.dto.LoginResponse;
import daw2a.gestioneventos.dto.RegisterRequest;
import daw2a.gestioneventos.dto.UsuarioDTO;
import daw2a.gestioneventos.exception.UsuarioDuplicadoException;
import daw2a.gestioneventos.exception.UsuarioNoEncontradoException;
import daw2a.gestioneventos.repo.UsuarioRepo;
import daw2a.gestioneventos.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class AuthService {

    private final UsuarioRepo usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final org.springframework.security.core.userdetails.UserDetailsService userDetailsService;

    private final Set<String> revokedTokens = java.util.Collections.synchronizedSet(java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>()));

    public AuthService(UsuarioRepo usuarioRepo,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtUtil jwtUtil,
                       org.springframework.security.core.userdetails.UserDetailsService userDetailsService) {
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Transactional
    public UsuarioDTO register(RegisterRequest request) {
        if (usuarioRepo.existsByUsername(request.getUsername())) {
            throw new UsuarioDuplicadoException("El usuario ya existe: " + request.getUsername());
        }
        if (usuarioRepo.existsByEmail(request.getEmail())) {
            throw new UsuarioDuplicadoException("El email ya existe: " + request.getEmail());
        }

        Usuario usuario = Usuario.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .rol(Rol.PARTICIPANTE)
                .build();

        usuario = usuarioRepo.save(usuario);
        return toDTO(usuario);
    }

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        String token = jwtUtil.generateToken(userDetails);

        return new LoginResponse(token, userDetails.getUsername(), userDetails.getAuthorities().iterator().next().getAuthority());
    }

    public UsuarioDTO me(String username) {
        Usuario usuario = usuarioRepo.findByUsername(username)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado: " + username));
        return toDTO(usuario);
    }

    public void logout(String jti) {
        if (jti != null) {
            revokedTokens.add(jti);
        }
    }

    public boolean isRevoked(String jti) {
        return jti != null && revokedTokens.contains(jti);
    }

    private UsuarioDTO toDTO(Usuario usuario) {
        return new UsuarioDTO(usuario.getId(), usuario.getUsername(), usuario.getEmail(), usuario.getRol());
    }
}
