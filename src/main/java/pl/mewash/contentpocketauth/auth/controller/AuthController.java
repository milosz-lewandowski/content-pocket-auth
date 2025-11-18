package pl.mewash.contentpocketauth.auth.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.mewash.contentpocketauth.auth.model.req.LoginRequest;
import pl.mewash.contentpocketauth.auth.model.req.RegisterRequest;
import pl.mewash.contentpocketauth.auth.model.resp.AuthResponse;
import pl.mewash.contentpocketauth.auth.model.resp.RegisterResponse;
import pl.mewash.contentpocketauth.auth.service.AuthService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest req) {
        RegisterResponse registerResponse = authService.register(req);
        return ResponseEntity.ok(registerResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        AuthResponse authResponse = authService.login(req.username(), req.password());
        return ResponseEntity.ok(authResponse);
    }
}
