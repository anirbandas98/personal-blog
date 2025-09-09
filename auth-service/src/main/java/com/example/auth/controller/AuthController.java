package com.example.auth.controller;
import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;
import com.example.auth.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired UserRepository userRepository;
    @Autowired JwtUtil jwtUtil;
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String,String> body){
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null) return ResponseEntity.badRequest().body("username/password required");
        if (userRepository.existsByUsername(username)) return ResponseEntity.badRequest().body("username exists");
        User u = new User();
        u.setUsername(username);
        u.setPassword(encoder.encode(password));
        userRepository.save(u);
        return ResponseEntity.ok(Map.of("message","registered"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String,String> body){
        String username = body.get("username");
        String password = body.get("password");
        var opt = userRepository.findByUsername(username);
        if (opt.isEmpty()) return ResponseEntity.status(401).body("invalid credentials");
        User u = opt.get();
        if (!encoder.matches(password, u.getPassword())) return ResponseEntity.status(401).body("invalid credentials");
        String token = jwtUtil.generateToken(username);
        return ResponseEntity.ok(Map.of("token",token));
    }
}
