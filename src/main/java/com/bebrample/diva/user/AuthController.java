package com.bebrample.diva.user;

import com.bebrample.diva.user.dto.LoginRequest;
import com.bebrample.diva.user.dto.RegisterRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<Void> loginToAccount(@Valid @RequestBody LoginRequest request){
        ResponseCookie cookie = authService.login(request.mail(), request.password());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }

    @PostMapping("/register")
    public ResponseEntity<Void> registerAccount(@Valid @RequestBody RegisterRequest request){
        authService.register(request.username(), request.mail(), request.password());
        return ResponseEntity.ok().build();
    }
}
