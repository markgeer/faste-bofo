package com.idgs15.faste_back.controller;

import com.idgs15.faste_back.dto.request.LoginRequest;
import com.idgs15.faste_back.dto.request.RegistroRequest;
import com.idgs15.faste_back.dto.response.ApiResponse;
import com.idgs15.faste_back.dto.response.AuthResponse;
import com.idgs15.faste_back.entity.Usuario;
import com.idgs15.faste_back.repository.UsuarioRepository;
import com.idgs15.faste_back.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    public AuthController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }
    
    @PostMapping("/registro")
    public ResponseEntity<ApiResponse> registro(@Valid @RequestBody RegistroRequest request) {
        String email = request.getEmail().trim();
        if (usuarioRepository.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse(false, "El email ya está registrado"));
        }
        
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre().trim());
        usuario.setEmail(email);
        usuario.setRol("user"); // 🔐 todo registro público es usuario normal
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setBio(request.getBio());
        
        usuarioRepository.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse(true, "Usuario registrado exitosamente"));
    }
    
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        // Mismo mensaje para email o contraseña incorrectos (no revela qué falló)
        var usuario = usuarioRepository.findByEmail(request.getEmail().trim())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email o contraseña incorrectos"));
        
        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email o contraseña incorrectos");
        }

        if (Boolean.FALSE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tu cuenta está desactivada");
        }
        
        String token = jwtUtil.generateToken(usuario.getEmail(), usuario.getRol());
        
        AuthResponse response = new AuthResponse();
        response.setToken(token);
        response.setId(usuario.getId());
        response.setEmail(usuario.getEmail());
        response.setNombre(usuario.getNombre());
        response.setRol(usuario.getRol());
        response.setAvatarUrl(usuario.getAvatarUrl());
        response.setBio(usuario.getBio());
        
        return ResponseEntity.ok(response);
    }
}