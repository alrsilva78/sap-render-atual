package com.sap.sap.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    // Busca do application.properties
    @Value("${jwt.secret}")
    private String secret;

    // 24 horas padrão
    @Value("${jwt.expiration:86400000}")
    private Long expiration;

    private Key getSigningKey() {

        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);

        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Gerar token
    public String generateToken(String cpf, String nome, String perfil) {

        Map<String, Object> claims = new HashMap<>();

        claims.put("cpf", cpf);
        claims.put("nome", nome);
        claims.put("perfil", perfil != null ? perfil : "ADMIN");

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(cpf)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // Validar token
    public boolean validateToken(String token) {

        try {

            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);

            return true;

        } catch (Exception e) {

            System.out.println("Erro ao validar token:");
            e.printStackTrace();

            return false;
        }
    }

    // Verificar expiração
    public boolean isTokenExpired(String token) {

        try {

            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return claims.getExpiration().before(new Date());

        } catch (Exception e) {

            e.printStackTrace();

            return true;
        }
    }

    // CPF
    public String getCpfFromToken(String token) {

        Claims claims = extractClaims(token);

        return claims.get("cpf", String.class);
    }

    // Nome
    public String getNomeFromToken(String token) {

        Claims claims = extractClaims(token);

        return claims.get("nome", String.class);
    }

    // Perfil
    public String getPerfilFromToken(String token) {

        Claims claims = extractClaims(token);

        return claims.get("perfil", String.class);
    }

    // Claims centralizado
    private Claims extractClaims(String token) {

        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}