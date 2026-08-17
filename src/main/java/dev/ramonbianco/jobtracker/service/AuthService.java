package dev.ramonbianco.jobtracker.service;

import dev.ramonbianco.jobtracker.domain.User;
import dev.ramonbianco.jobtracker.dto.auth.AuthResponse;
import dev.ramonbianco.jobtracker.dto.auth.LoginRequest;
import dev.ramonbianco.jobtracker.dto.auth.RegisterRequest;
import dev.ramonbianco.jobtracker.exception.EmailAlreadyInUseException;
import dev.ramonbianco.jobtracker.repository.UserRepository;
import dev.ramonbianco.jobtracker.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyInUseException(request.email());
        }

        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .build();

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved.getEmail(), saved.getId());

        return AuthResponse.of(token, saved.getId(), saved.getName(), saved.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalStateException("Usuário autenticado não encontrado"));

        String token = jwtService.generateToken(user.getEmail(), user.getId());

        return AuthResponse.of(token, user.getId(), user.getName(), user.getEmail());
    }
}
