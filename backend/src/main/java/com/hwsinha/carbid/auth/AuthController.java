package com.hwsinha.carbid.auth;

import com.hwsinha.carbid.auth.dto.LoginRequest;
import com.hwsinha.carbid.auth.dto.LoginResponse;
import com.hwsinha.carbid.auth.dto.RegisterRequest;
import com.hwsinha.carbid.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@SecurityRequirements
@Tag(name = "Auth", description = "Register and log in")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a buyer account")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest request){
        UserResponse body=authService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PostMapping("/login")
    @Operation(summary = "Log in and get a token")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request){
        LoginResponse body=authService.login(request);
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }
}
