// AuthController.java - CRIAR ESTE CONTROLLER
package com.sap.sap.Controller;

import com.sap.sap.Security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String cpf = credentials.get("cpf");
        String password = credentials.get("password");
        
        // 🔥 AQUI VOCÊ DEVE VALIDAR AS CREDENCIAIS NO BANCO
        // Por enquanto, exemplo simples:
        if ("admin".equals(cpf) && "admin".equals(password)) {
            String token = jwtUtil.generateToken(cpf, "Administrador", "ADMIN");
            
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("cpf", cpf);
            response.put("nome", "Administrador");
            response.put("perfil", "ADMIN");
            
            return ResponseEntity.ok(response);
        }
        
        return ResponseEntity.status(401).body(Map.of("error", "Credenciais inválidas"));
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verifyToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            boolean isValid = jwtUtil.validateToken(token);
            
            Map<String, Object> response = new HashMap<>();
            response.put("valid", isValid);
            if (isValid) {
                response.put("cpf", jwtUtil.getCpfFromToken(token));
                response.put("nome", jwtUtil.getNomeFromToken(token));
            }
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(401).body(Map.of("valid", false));
    }
}