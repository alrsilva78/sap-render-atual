package com.sap.sap.Security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) 
            throws ServletException, IOException {
        
        String path = request.getRequestURI();
        String method = request.getMethod();
        
        // 🔥 ENDPOINTS PÚBLICOS (não precisam de token)
        String[] publicPaths = {
            // ========== ROTAS DO REACT (FRONTEND INTEGRADO) ==========
            "/",                    // RAIZ - serve o index.html
            "/index.html",         // Página principal
            "/static",             // Arquivos estáticos do React
            "/static/",            // Arquivos estáticos do React (com barra)
            "/manifest.json",      // Manifest do PWA
            "/favicon.ico",        // Ícone do site
            "/logo192.png",        // Logo
            "/logo512.png",        // Logo
            
            // Rotas do React (SPA)
            "/login",
            "/formulario", 
            "/consulta",
            "/esqueci-senha",
            "/resetar-senha",
            "/painel",
            "/relatorio-geral",
            "/consulta-avaliacao",
            
            // Rotas de autenticação
            "/api/administradores/login",
            "/api/administradores/check",
            "/api/administradores/recuperar-senha",
            "/api/administradores/resetar-senha",
            "/api/auth/login",
            "/api/auth/refresh",
            "/api/auth/verify",
            "/api/dashboard/teste",
            
            // Rotas públicas de solicitações (criação e consulta)
            "/home/solicitacoes",
            "/home/solicitacoes/consultar/",
            "/home/solicitacoes/protocolo/",
            "/home/solicitacoes/historico/",
            "/home/solicitacoes/download/",
            
            // Rotas de imagens
            "/home/solicitacoes/imagens/",
            "/home/solicitacoes/imagem/",
            "/uploads/",
        };
        
        // 🔥 ROTAS PROTEGIDAS - exigem token e perfil ADMIN
        String[] protectedPaths = {
            "/admin/avaliacoes",           // Dashboard de avaliações
            "/admin/avaliacoes/",          
            "/admin/avaliacoes/dashboard",
            "/api/administradores",        // Gerenciamento de usuários (listar, criar)
            "/api/administradores/",       // Gerenciamento de usuários (editar, deletar, buscar por ID)
        };
        
        // Verificar se é uma requisição de arquivo estático
        boolean isStaticFile = path.endsWith(".js") ||
                               path.endsWith(".css") ||
                               path.endsWith(".json") ||
                               path.endsWith(".ico") ||
                               path.endsWith(".png") ||
                               path.endsWith(".jpg") ||
                               path.endsWith(".jpeg") ||
                               path.endsWith(".svg") ||
                               path.endsWith(".gif") ||
                               path.endsWith(".webp") ||
                               path.endsWith(".woff") ||
                               path.endsWith(".woff2") ||
                               path.endsWith(".ttf") ||
                               path.endsWith(".eot");
        
        // Verificar se é uma requisição de imagem
        boolean isImageRequest = path.contains("/imagens/") || 
                                 path.contains("/imagem/") ||
                                 path.contains("/uploads/") ||
                                 path.matches(".*/imagem/.*/\\d+") ||
                                 path.endsWith(".jpg") || 
                                 path.endsWith(".png") || 
                                 path.endsWith(".jpeg") || 
                                 path.endsWith(".gif") ||
                                 path.endsWith(".heic") ||
                                 path.endsWith(".heif");
        
        // Verificar se é rota do React
        boolean isReactRoute = !path.startsWith("/api/") && 
                               !path.startsWith("/home/") && 
                               !path.startsWith("/admin/") &&
                               !path.startsWith("/uploads/") &&
                               !path.equals("/error");
        
        // Se for arquivo estático, liberar sem token
        if (isStaticFile) {
            System.out.println("📁 Arquivo estático (liberado): " + path);
            filterChain.doFilter(request, response);
            return;
        }
        
        // Se for rota do React, liberar sem token (SPA)
        if (isReactRoute) {
            System.out.println("🌐 Rota do React (liberada): " + path);
            filterChain.doFilter(request, response);
            return;
        }
        
        // Verificar se é endpoint público
        for (String publicPath : publicPaths) {
            if (path.equals(publicPath) || path.startsWith(publicPath)) {
                System.out.println("🔓 Rota pública (sem token): " + method + " " + path);
                filterChain.doFilter(request, response);
                return;
            }
        }
        
        // Se for requisição de imagem, permitir sem token
        if (isImageRequest) {
            System.out.println("🖼️ Requisição de imagem (sem token): " + path);
            filterChain.doFilter(request, response);
            return;
        }
        
        // Verificar se é consulta por CPF
        if (method.equals("GET") && path.matches("/home/solicitacoes/consultar/.*")) {
            System.out.println("🔓 Consulta pública por CPF (sem token): " + path);
            filterChain.doFilter(request, response);
            return;
        }
        
        // Verificar se é consulta por protocolo
        if (method.equals("GET") && path.matches("/home/solicitacoes/protocolo/.*")) {
            System.out.println("🔓 Consulta pública por protocolo (sem token): " + path);
            filterChain.doFilter(request, response);
            return;
        }
        
        // Verificar se é criação de solicitação
        if (method.equals("POST") && path.equals("/home/solicitacoes")) {
            System.out.println("🔓 Criação pública de solicitação (sem token): " + path);
            filterChain.doFilter(request, response);
            return;
        }
        
        // Verificar se a rota é protegida
        boolean isProtectedRoute = false;
        for (String protectedPath : protectedPaths) {
            if (path.startsWith(protectedPath)) {
                isProtectedRoute = true;
                break;
            }
        }
        
        if (!isProtectedRoute) {
            System.out.println("🔓 Rota pública (sem token): " + method + " " + path);
            filterChain.doFilter(request, response);
            return;
        }
        
        // ROTAS PROTEGIDAS - precisam de token
        String authorizationHeader = request.getHeader("Authorization");
        
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            System.out.println("❌ Token não fornecido para rota protegida: " + method + " " + path);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Token não fornecido\"}");
            return;
        }
        
        String token = authorizationHeader.substring(7);
        
        try {
            if (jwtUtil.validateToken(token)) {
                String cpf = jwtUtil.getCpfFromToken(token);
                String nome = jwtUtil.getNomeFromToken(token);
                String perfil = jwtUtil.getPerfilFromToken(token);
                
                // Verificar se tem permissão de ADMIN
                if (perfil == null || !perfil.equals("ADMIN")) {
                    System.out.println("❌ Usuário sem permissão de ADMIN: " + nome + " - Perfil: " + perfil);
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\": \"Acesso negado. Permissão de administrador necessária.\"}");
                    return;
                }
                
                request.setAttribute("cpf", cpf);
                request.setAttribute("nome", nome);
                request.setAttribute("perfil", perfil);
                
                System.out.println("✅ Token válido para rota protegida: " + method + " " + path + " - Admin: " + nome);
                filterChain.doFilter(request, response);
                return;
            } else {
                System.out.println("❌ Token inválido para rota protegida: " + path);
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\": \"Token inválido ou expirado\"}");
                return;
            }
        } catch (Exception e) {
            System.out.println("❌ Erro ao validar token: " + e.getMessage());
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Erro ao validar token\"}");
            return;
        }
    }
}