package com.aryaman.ticketX.controller;

import com.aryaman.ticketX.dto.AuthenticationResponse;
import com.aryaman.ticketX.dto.LoginRequest;
import com.aryaman.ticketX.dto.RegisterRequest;
import com.aryaman.ticketX.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

  private final UserService userService;

  public AuthenticationController(UserService userService) {
    this.userService = userService;
  }


  @PostMapping("/register")
  public ResponseEntity<AuthenticationResponse> register(
      @RequestBody RegisterRequest registerRequest) {
    AuthenticationResponse response = userService.register(registerRequest);
    return ResponseEntity.ok(response);

  }

  @PostMapping("/login")
  public ResponseEntity<AuthenticationResponse> login(@RequestBody LoginRequest loginRequest) {
    AuthenticationResponse response = userService.login(loginRequest);

    return ResponseEntity.ok(response);
  }


}