package com.sap.sap.Controller;

import com.sap.sap.Entity.Administrador;
import com.sap.sap.Repository.AdministradorRepository;
import com.sap.sap.Security.JwtUtil; // Você precisará criar esta classe
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class LoginCController {

    @Autowired
    private AdministradorRepository administradorRepository;
    
    @Autowired
    private JwtUtil jwtUtil; // Utilitário para gerar/validar JWT

    // 🔥 ENDPOINT PARA VERIFICAR SE CPF É ADMIN
    @GetMapping("/check/{cpf}")
    public ResponseEntity<Map<String, Boolean>> verificarAdmin(@PathVariable String cpf) {
        String cpfLimpo = cpf.replaceAll("\\D", "");
        
        System.out.println("=== VERIFICANDO ADMIN ===");
        System.out.println("CPF recebido: " + cpf);
        System.out.println("CPF limpo: " + cpfLimpo);
        
        Optional<Administrador> admin = administradorRepository.findByCpf(cpfLimpo);
        
        Map<String, Boolean> response = new HashMap<>();
        
        if (admin.isPresent()) {
            System.out.println("Administrador encontrado: " + admin.get().getNome());
            System.out.println("Está ativo? " + admin.get().isAtivo());
            response.put("isAdmin", admin.get().isAtivo());
        } else {
            System.out.println("Nenhum administrador encontrado com CPF: " + cpfLimpo);
            response.put("isAdmin", false);
        }
        
        System.out.println("Resposta: " + response);
        
        return ResponseEntity.ok(response);
    }
    
    // 🔥 NOVO ENDPOINT: LOGIN COM JWT
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        String cpf = loginData.get("cpf");
        
        if (cpf == null || cpf.trim().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "CPF é obrigatório");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        String cpfLimpo = cpf.replaceAll("\\D", "");
        
        System.out.println("=== TENTATIVA DE LOGIN ===");
        System.out.println("CPF recebido: " + cpf);
        System.out.println("CPF limpo: " + cpfLimpo);
        
        Optional<Administrador> adminOpt = administradorRepository.findByCpf(cpfLimpo);
        
        Map<String, Object> response = new HashMap<>();
        
        if (adminOpt.isPresent()) {
            Administrador admin = adminOpt.get();
            
            if (!admin.isAtivo()) {
                System.out.println("Administrador inativo: " + admin.getNome());
                response.put("success", false);
                response.put("message", "Administrador inativo. Contate o suporte.");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }
            
            System.out.println("Login bem-sucedido para: " + admin.getNome());
            
            // Gerar token JWT
            String token = jwtUtil.generateToken(admin.getCpf(), admin.getNome(), admin.getPerfil());
            
            response.put("success", true);
            response.put("message", "Login realizado com sucesso");
            response.put("token", token);
            response.put("admin", Map.of(
                "id", admin.getId(),
                "nome", admin.getNome(),
                "cpf", admin.getCpf(),
                "perfil", admin.getPerfil()
            ));
            
            return ResponseEntity.ok(response);
            
        } else {
            System.out.println("Administrador não encontrado com CPF: " + cpfLimpo);
            response.put("success", false);
            response.put("message", "CPF não autorizado para acesso administrativo");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }
    
    // 🔥 ENDPOINT PARA VALIDAR TOKEN (opcional)
    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateToken(@RequestHeader("Authorization") String authorization) {
        Map<String, Object> response = new HashMap<>();
        
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            response.put("valid", false);
            response.put("message", "Token não fornecido");
            return ResponseEntity.badRequest().body(response);
        }
        
        String token = authorization.substring(7);
        
        if (jwtUtil.validateToken(token)) {
            String cpf = jwtUtil.getCpfFromToken(token);
            Optional<Administrador> admin = administradorRepository.findByCpf(cpf);
            
            response.put("valid", true);
            response.put("cpf", cpf);
            response.put("nome", admin.map(Administrador::getNome).orElse(null));
        } else {
            response.put("valid", false);
            response.put("message", "Token inválido ou expirado");
        }
        
        return ResponseEntity.ok(response);
    }
    
    // 🔥 ENDPOINT PARA LOGOUT (opcional - apenas para limpar token no cliente)
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        Map<String, String> response = new HashMap<>();
        response.put("success", "true");
        response.put("message", "Logout realizado com sucesso");
        return ResponseEntity.ok(response);
    }
}