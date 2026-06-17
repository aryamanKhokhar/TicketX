package com.hamidfarmani.ticketmaster.service;

import com.hamidfarmani.ticketmaster.config.security.JwtService;
import com.hamidfarmani.ticketmaster.dto.AuthenticationResponse;
import com.hamidfarmani.ticketmaster.dto.LoginRequest;
import com.hamidfarmani.ticketmaster.dto.RegisterRequest;
import com.hamidfarmani.ticketmaster.model.Role;
import com.hamidfarmani.ticketmaster.model.User;
import com.hamidfarmani.ticketmaster.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {


  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;

  public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
      JwtService jwtService, AuthenticationManager authenticationManager) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.authenticationManager = authenticationManager;
  }


  public AuthenticationResponse register(RegisterRequest registerRequest) {

    boolean existsByEmail = userRepository.existsByEmail(registerRequest.getEmail());

    if(existsByEmail) {
      throw new RuntimeException("Email already exists");
    }

    User user = User.builder()
        .firstName(registerRequest.getFirstName())
        .lastName(registerRequest.getLastName())
        .email(registerRequest.getEmail())
        .password(passwordEncoder.encode(registerRequest.getPassword()))
        .role(Role.USER)
        .build();



    userRepository.save(user);

    String jwt = jwtService.generateToken(user);
    return AuthenticationResponse.builder()
        .token(jwt)
        .build();
  }

  public AuthenticationResponse login(LoginRequest loginRequest) {
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(loginRequest.getEmail(),
            loginRequest.getPassword()));

    User user = userRepository.findByEmail(loginRequest.getEmail())
        .orElseThrow(() -> new UsernameNotFoundException("User not found"));

    String jwt = jwtService.generateToken(user);
    return AuthenticationResponse.builder()
        .token(jwt)
        .build();
  }
}
