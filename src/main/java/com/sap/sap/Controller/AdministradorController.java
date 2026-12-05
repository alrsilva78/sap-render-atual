package com.sap.sap.Controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sap.sap.Dto.LoginRequest;
import com.sap.sap.Dto.RecuperacaoSenhaRequest;
import com.sap.sap.Dto.RedefinirSenhaRequest;
import com.sap.sap.Entity.Administrador;
import com.sap.sap.Repository.AdministradorRepository;
import com.sap.sap.Service.EmailService;
import com.sap.sap.Service.TokenService;
import com.sap.sap.Security.JwtUtil;
import com.sap.sap.Security.EncryptionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/administradores")
@CrossOrigin(origins = "*")
public class AdministradorController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AdministradorRepository administradorRepository;
    
    @Autowired
    private TokenService tokenService;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Value("${client.host:https://sap-app-2r31.onrender.com}")
    private String frontendUrl;

    // 🔐 Método para buscar por CPF (IGUAL AO SOLICITACAOCONTROLLER)
    private Optional<Administrador> findByCpf(String cpf) {
        String cpfLimpo = cpf.replaceAll("\\D", "");
        String cpfEncrypted = EncryptionUtil.encrypt(cpfLimpo);
        return administradorRepository.findByCpf(cpfEncrypted);
    }
    
    // 🔓 Método para descriptografar CPF (IGUAL AO SOLICITACAOCONTROLLER)
    private String decryptCpf(String cpfEncrypted) {
        if (cpfEncrypted == null) return null;
        return EncryptionUtil.decrypt(cpfEncrypted);
    }
    
    // 🔐 Método para criptografar CPF (IGUAL AO SOLICITACAOCONTROLLER)
    private String encryptCpf(String cpf) {
        if (cpf == null) return null;
        String cpfLimpo = cpf.replaceAll("\\D", "");
        return EncryptionUtil.encrypt(cpfLimpo);
    }
    
    // 📦 Converter para resposta (IGUAL AO SOLICITACAOCONTROLLER - descriptografa o CPF)
    private Map<String, Object> usuarioParaResposta(Administrador admin) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", admin.getId());
        response.put("nome", admin.getNome());
        response.put("cpf", decryptCpf(admin.getCpf())); // 🔓 DESCRIPTOGRAFA
        response.put("email", admin.getEmail());
        response.put("telefone", admin.getTelefone());
        response.put("ativo", admin.isAtivo());
        response.put("perfil", admin.getPerfil());
        return response;
    }
    
    private List<Map<String, Object>> listaUsuariosParaResposta(List<Administrador> usuarios) {
        return usuarios.stream()
            .map(this::usuarioParaResposta)
            .collect(Collectors.toList());
    }

    // ==================== LOGIN ====================
    @PostMapping("/login")
    public ResponseEntity<?> loginAdministrador(@RequestBody LoginRequest request) {
        try {
            String cpfLimpo = request.getCpf().replaceAll("\\D", "");
            String cpfEncrypted = EncryptionUtil.encrypt(cpfLimpo);
            
            Optional<Administrador> adminOpt = administradorRepository.findByCpf(cpfEncrypted);
            
            if (adminOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "CPF ou senha inválidos"));
            }
            
            Administrador admin = adminOpt.get();
            
            if (!passwordEncoder.matches(request.getSenha(), admin.getSenha())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "CPF ou senha inválidos"));
            }
            
            if (!admin.isAtivo()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Usuário inativo. Contate o suporte."));
            }
            
            String token = jwtUtil.generateToken(admin.getCpf(), admin.getNome(), admin.getPerfil());
            
            Map<String, Object> response = usuarioParaResposta(admin);
            response.put("token", token);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erro interno: " + e.getMessage()));
        }
    }
    
    // ==================== VERIFICAR ADMIN ====================
    @GetMapping("/check/{cpf}")
    public ResponseEntity<?> verificarAdmin(@PathVariable String cpf) {
        try {
            Optional<Administrador> adminOpt = findByCpf(cpf);
            boolean isAdmin = adminOpt.isPresent() && adminOpt.get().isAtivo();
            return ResponseEntity.ok(Map.of("isAdmin", isAdmin));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", e.getMessage()));
        }
    }
    
    // ==================== LISTAR TODOS (COM CPF DESCRIPTOGRAFADO) ====================
    @GetMapping
    public ResponseEntity<?> listarUsuarios(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            String perfil = validarTokenAdmin(authHeader);
            if (perfil == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Acesso negado. Permissão de administrador necessária."));
            }
            
            List<Administrador> usuarios = administradorRepository.findAll();
            for (Administrador u : usuarios) {
                u.setSenha(null);
            }
            
            return ResponseEntity.ok(listaUsuariosParaResposta(usuarios));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erro ao listar usuários: " + e.getMessage()));
        }
    }
    
    // ==================== BUSCAR POR ID ====================
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarUsuario(@PathVariable Long id, 
                                           @RequestHeader("Authorization") String authHeader) {
        try {
            String perfil = validarTokenAdmin(authHeader);
            if (perfil == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Acesso negado"));
            }
            
            Optional<Administrador> usuario = administradorRepository.findById(id);
            if (usuario.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Usuário não encontrado"));
            }
            
            usuario.get().setSenha(null);
            return ResponseEntity.ok(usuarioParaResposta(usuario.get()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erro ao buscar usuário: " + e.getMessage()));
        }
    }
    
    // ==================== CRIAR NOVO USUÁRIO (CRIPTOGRAFA CPF IGUAL SOLICITACAO) ====================
    @PostMapping
    public ResponseEntity<?> cadastrarAdministrador(@RequestBody Administrador administrador,
                                                     @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            String perfil = validarTokenAdmin(authHeader);
            if (perfil == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "message", "Acesso negado. Permissão de administrador necessária."));
            }
            
            // 🔐 CRIPTOGRAFA O CPF (IGUAL AO SOLICITACAOCONTROLLER)
            String cpfLimpo = administrador.getCpf().replaceAll("\\D", "");
            String cpfEncrypted = EncryptionUtil.encrypt(cpfLimpo);
            
            // Verifica se CPF já existe (com CPF criptografado)
            Optional<Administrador> existente = administradorRepository.findByCpf(cpfEncrypted);
            if (existente.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("success", false, "message", "CPF já cadastrado"));
            }
            
            // Verifica email duplicado
            if (administrador.getEmail() != null && !administrador.getEmail().trim().isEmpty()) {
                List<Administrador> emailExistente = administradorRepository.findByEmail(administrador.getEmail().trim());
                if (emailExistente != null && !emailExistente.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body(Map.of("success", false, "message", "E-mail já cadastrado por outro usuário"));
                }
            }
            
            // 🔐 SETA O CPF CRIPTOGRAFADO
            administrador.setCpf(cpfEncrypted);
            
            if (administrador.getPerfil() == null || administrador.getPerfil().isEmpty()) {
                administrador.setPerfil("OPERADOR");
            }
            
            administrador.setSenha(passwordEncoder.encode(administrador.getSenha()));
            administrador.setAtivo(true);
            administrador.setDataCadastro(LocalDateTime.now());
            
            if (administrador.getEmail() != null && administrador.getEmail().trim().isEmpty()) {
                administrador.setEmail(null);
            }
            
            Administrador novoAdmin = administradorRepository.save(administrador);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Usuário criado com sucesso!");
            response.put("usuario", usuarioParaResposta(novoAdmin));
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Erro ao criar usuário: " + e.getMessage()));
        }
    }
    
    // ==================== ATUALIZAR USUÁRIO ====================
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarUsuario(@PathVariable Long id,
                                              @RequestBody Administrador administradorAtualizado,
                                              @RequestHeader("Authorization") String authHeader) {
        try {
            String perfil = validarTokenAdmin(authHeader);
            if (perfil == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "message", "Acesso negado"));
            }
            
            Optional<Administrador> usuarioOpt = administradorRepository.findById(id);
            if (usuarioOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "Usuário não encontrado"));
            }
            
            Administrador usuario = usuarioOpt.get();
            
            // Atualizar email
            if (administradorAtualizado.getEmail() != null && !administradorAtualizado.getEmail().trim().isEmpty()) {
                List<Administrador> emailExistente = administradorRepository.findByEmail(administradorAtualizado.getEmail().trim());
                emailExistente.removeIf(u -> u.getId().equals(id));
                if (!emailExistente.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body(Map.of("success", false, "message", "E-mail já cadastrado por outro usuário"));
                }
                usuario.setEmail(administradorAtualizado.getEmail().trim());
            } else if (administradorAtualizado.getEmail() != null && administradorAtualizado.getEmail().trim().isEmpty()) {
                usuario.setEmail(null);
            }
            
            if (administradorAtualizado.getNome() != null) {
                usuario.setNome(administradorAtualizado.getNome());
            }
            if (administradorAtualizado.getTelefone() != null) {
                usuario.setTelefone(administradorAtualizado.getTelefone());
            }
            if (administradorAtualizado.getPerfil() != null) {
                usuario.setPerfil(administradorAtualizado.getPerfil());
            }
            if (administradorAtualizado.getAtivo() != null) {
                usuario.setAtivo(administradorAtualizado.getAtivo());
            }
            
            // 🔐 Se for atualizar CPF, criptografa novamente
            if (administradorAtualizado.getCpf() != null && !administradorAtualizado.getCpf().isEmpty()) {
                String cpfLimpo = administradorAtualizado.getCpf().replaceAll("\\D", "");
                String cpfEncrypted = EncryptionUtil.encrypt(cpfLimpo);
                
                Optional<Administrador> existente = administradorRepository.findByCpf(cpfEncrypted);
                if (existente.isPresent() && !existente.get().getId().equals(id)) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body(Map.of("success", false, "message", "CPF já cadastrado por outro usuário"));
                }
                usuario.setCpf(cpfEncrypted);
            }
            
            if (administradorAtualizado.getSenha() != null && !administradorAtualizado.getSenha().isEmpty()) {
                usuario.setSenha(passwordEncoder.encode(administradorAtualizado.getSenha()));
            }
            
            Administrador salvo = administradorRepository.save(usuario);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Usuário atualizado com sucesso!");
            response.put("usuario", usuarioParaResposta(salvo));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Erro ao atualizar usuário: " + e.getMessage()));
        }
    }
    
    // ==================== DELETAR USUÁRIO ====================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarUsuario(@PathVariable Long id,
                                            @RequestHeader("Authorization") String authHeader) {
        try {
            String perfil = validarTokenAdmin(authHeader);
            if (perfil == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "message", "Acesso negado"));
            }
            
            if (!administradorRepository.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "Usuário não encontrado"));
            }
            
            administradorRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Usuário excluído com sucesso"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Erro ao excluir usuário: " + e.getMessage()));
        }
    }
    
    // ==================== RECUPERAR SENHA (ESQUECI MINHA SENHA) ====================
    @PostMapping("/recuperar-senha")
    public ResponseEntity<?> solicitarRecuperacaoSenha(@RequestBody RecuperacaoSenhaRequest request) {
        try {
            String cpfLimpo = request.getCpf().replaceAll("\\D", "");
            String cpfEncrypted = EncryptionUtil.encrypt(cpfLimpo);
            
            Optional<Administrador> adminOpt = administradorRepository.findByCpf(cpfEncrypted);
            
            // Segurança: não revela se o CPF existe ou não
            if (adminOpt.isEmpty()) {
                return ResponseEntity.ok(Map.of("message", "Se o CPF estiver cadastrado, você receberá um email com instruções"));
            }
            
            Administrador admin = adminOpt.get();
            
            if (admin.getEmail() == null || admin.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Este CPF não possui email cadastrado. Entre em contato com o suporte."));
            }
            
            if (!admin.isAtivo()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Usuário inativo. Contate o suporte."));
            }
            
            // Gera token de recuperação
            String resetToken = tokenService.gerarTokenReset(cpfLimpo);
            
            admin.setResetToken(resetToken);
            admin.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
            administradorRepository.save(admin);
            
            // Envia email com link de recuperação
            String linkRecuperacao = frontendUrl + "/resetar-senha?token=" + resetToken;
            String corpoEmail = String.format(
                "Olá %s,\n\n" +
                "Recebemos uma solicitação para redefinir sua senha no Sistema SAP.\n\n" +
                "Clique no link abaixo para criar uma nova senha:\n" +
                "%s\n\n" +
                "Este link é válido por 1 hora.\n\n" +
                "Se você não solicitou esta alteração, ignore este email.\n\n" +
                "Atenciosamente,\n" +
                "Equipe SAP",
                admin.getNome(), linkRecuperacao
            );
            
            emailService.enviarEmailTexto(admin.getEmail(), "Recuperação de Senha - SAP", corpoEmail);
            
            return ResponseEntity.ok(Map.of("message", "Email enviado com sucesso! Verifique sua caixa de entrada."));
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erro ao processar solicitação: " + e.getMessage()));
        }
    }
    
    // ==================== REDEFINIR SENHA ====================
    @PostMapping("/resetar-senha")
    public ResponseEntity<?> resetarSenha(@RequestBody RedefinirSenhaRequest request) {
        try {
            if (!request.getNovaSenha().equals(request.getConfirmarSenha())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "As senhas não coincidem"));
            }
            
            if (request.getNovaSenha().length() < 6) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "A senha deve ter no mínimo 6 caracteres"));
            }
            
            String cpfLimpo = tokenService.validarTokenReset(request.getToken());
            
            if (cpfLimpo == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Token inválido ou expirado. Solicite uma nova recuperação."));
            }
            
            String cpfEncrypted = EncryptionUtil.encrypt(cpfLimpo);
            Optional<Administrador> adminOpt = administradorRepository.findByCpf(cpfEncrypted);
            
            if (adminOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Usuário não encontrado"));
            }
            
            Administrador admin = adminOpt.get();
            
            if (admin.getResetToken() == null || !admin.getResetToken().equals(request.getToken())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Token inválido"));
            }
            
            if (admin.getResetTokenExpiry() == null || admin.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Token expirado. Solicite uma nova recuperação."));
            }
            
            admin.setSenha(passwordEncoder.encode(request.getNovaSenha()));
            admin.setResetToken(null);
            admin.setResetTokenExpiry(null);
            administradorRepository.save(admin);
            
            return ResponseEntity.ok(Map.of("message", "Senha redefinida com sucesso! Faça login com sua nova senha."));
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erro ao redefinir senha: " + e.getMessage()));
        }
    }
    
    // ==================== VALIDAR TOKEN ADMIN ====================
    private String validarTokenAdmin(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        
        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return null;
        }
        
        String perfil = jwtUtil.getPerfilFromToken(token);
        if (perfil == null || !perfil.equals("ADMIN")) {
            return null;
        }
        
        return perfil;
    }
   
}