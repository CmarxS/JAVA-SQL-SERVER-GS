package br.com.fiap.Goals.service;

import br.com.fiap.Goals.dto.auth.AuthResponseDTO;
import br.com.fiap.Goals.dto.auth.LoginRequestDTO;
import br.com.fiap.Goals.dto.auth.RegisterRequestDTO;
import br.com.fiap.Goals.exception.BusinessException;
import br.com.fiap.Goals.model.Role;
import br.com.fiap.Goals.model.User;
import br.com.fiap.Goals.repository.UserRepository;
import br.com.fiap.Goals.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {
        log.info("Attempting to register user with email: {}", request.getEmail());
        
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            log.warn("Registration failed: email already registered - {}", request.getEmail());
            throw new BusinessException("Email já cadastrado");
        }

        try {
            User user = User.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .passwordHash(passwordEncoder.encode(request.getPassword()))
                    .role(Role.USER)
                    .build();

            log.debug("Saving new user: {}", request.getEmail());
            user = userRepository.save(user);
            log.info("User successfully registered with ID: {}", user.getId());

            String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

            return AuthResponseDTO.builder()
                    .token(token)
                    .type("Bearer")
                    .userId(user.getId())
                    .name(user.getName())
                    .email(user.getEmail())
                    .role(user.getRole().name())
                    .build();
        } catch (Exception e) {
            log.error("Error registering user: {}", e.getMessage(), e);
            throw new BusinessException("Erro ao cadastrar usuário: " + e.getMessage());
        }
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new BusinessException("User not found"));

            String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

            return AuthResponseDTO.builder()
                    .token(token)
                    .type("Bearer")
                    .userId(user.getId())
                    .name(user.getName())
                    .email(user.getEmail())
                    .role(user.getRole().name())
                    .build();

        } catch (AuthenticationException e) {
            throw new BusinessException("Invalid email or password");
        }
    }
}
