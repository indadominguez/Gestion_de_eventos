package daw2a.gestioneventos.security;

import daw2a.gestioneventos.servicio.AuthService;
import org.springframework.context.annotation.Profile;
import daw2a.gestioneventos.security.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
@Profile("test")
public class TestSecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> User.builder()
                .username(username)
                .password(passwordEncoder().encode("password"))
                .roles("PARTICIPANTE")
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Bean
    public JwtUtil jwtUtil() {
        return new JwtUtil("test-secret-key-for-testing-purposes-only", 86400000);
    }

    @Bean
    public AuthService authService(
            daw2a.gestioneventos.repo.UsuarioRepo usuarioRepo,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtUtil jwtUtil,
            org.springframework.security.core.userdetails.UserDetailsService userDetailsService) {
        return new AuthService(
                usuarioRepo, passwordEncoder, authenticationManager, jwtUtil, userDetailsService
        );
    }
}
