package com.example.gestionformation.controllers;

import com.example.gestionformation.dto.JwtRequest;
import com.example.gestionformation.dto.JwtResponse;
import com.example.gestionformation.entity.User;
import com.example.gestionformation.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class AuthController {
    @Autowired
    private AuthenticationManager authenticationManager;

//    @Autowired
//    private JwtUtil jwtUtil;
    @Autowired
    private AuthService authService;



    @PostMapping("/authenticate")
    public ResponseEntity<JwtResponse> login(@RequestBody  JwtRequest jwtRequest) {
        try {

            JwtResponse jwtResponse = authService.authenticate(jwtRequest);

            //System.out.println(jwtResponse);

            return ResponseEntity.ok(jwtResponse);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new JwtResponse("Role",e.getMessage()));
        }
    }




}
