//package com.project.safedrive.service.impl;
//
//import com.project.safedrive.config.security.JwtService;
//import com.project.safedrive.model.DTO.AuthResponse;
//import com.project.safedrive.model.DTO.LoginRequest;
//import com.project.safedrive.model.DTO.RegisterRequest;
//import com.project.safedrive.model.User;
//import com.project.safedrive.repository.user.UserRepository;
//import com.project.safedrive.service.AuthService;
//import jakarta.transaction.Transactional;
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//
//@Service
//@RequiredArgsConstructor
//@Transactional
//public class AuthServiceImpl implements AuthService {
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private JwtService jwtService;
//
//    @Override
//    public AuthResponse login(LoginRequest request) {
//        User user = userRepository.findByEmail(request.getEmail())
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        // check password (nên dùng BCrypt)
//        String token = jwtService.generateToken(user);
//
//        return new AuthResponse(token);
//    }
//
//    @Override
//    public AuthResponse register(RegisterRequest request) {
//        User user = new User();
//        user.setEmail(request.getEmail());
//        user.setPassword(request.getPassword());
//
//        userRepository.save(user);
//
//        String token = jwtService.generateToken(user);
//        return new AuthResponse(token);
//    }
//}
