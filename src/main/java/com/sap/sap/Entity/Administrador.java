package com.sap.sap.Entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

@Entity
@Table(name = "administradores")
public class Administrador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 255) // 🔥 MUDANÇA: length de 11 para 255 (CPF criptografado ocupa mais espaço)
    private String cpf;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Column(name = "data_cadastro")
    private LocalDateTime dataCadastro;

    @Column(length = 100)
    private String email;

    @Column(nullable = false, length = 255)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String senha;
    
    @Column(nullable = false, length = 50)
    private String perfil = "ADMIN";

    @Column(name = "reset_token", length = 255)
    private String resetToken;

    @Column(name = "reset_token_expiry")
    private LocalDateTime resetTokenExpiry;

    // Construtores
    public Administrador() {
        this.dataCadastro = LocalDateTime.now();
        this.ativo = true;
        this.perfil = "ADMIN";
    }

    public Administrador(String nome, String cpf, String telefone, String email, String senha) {
        this.nome = nome;
        setCpf(cpf); // 🔥 Usa o setter que já limpa os dígitos
        this.telefone = telefone;
        this.email = email;
        this.senha = senha;
        this.dataCadastro = LocalDateTime.now();
        this.ativo = true;
        this.perfil = "ADMIN";
    }
    
    public Administrador(String nome, String cpf, String telefone, String email, String senha, String perfil) {
        this.nome = nome;
        setCpf(cpf);
        this.telefone = telefone;
        this.email = email;
        this.senha = senha;
        this.dataCadastro = LocalDateTime.now();
        this.ativo = true;
        this.perfil = perfil != null ? perfil : "ADMIN";
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf; // 🔥 Retorna o valor criptografado (será descriptografado no Controller)
    }

    public void setCpf(String cpf) {
        // 🔥 MUDANÇA IMPORTANTE: NÃO remove dígitos se já estiver criptografado
        // O controller que decide quando limpar ou não
        if (cpf != null) {
            // Verifica se o CPF já está criptografado (base64)
            boolean isEncrypted = cpf.matches("^[A-Za-z0-9+/]+=*$");
            
            if (!isEncrypted) {
                // Se não está criptografado, remove dígitos (é CPF limpo)
                this.cpf = cpf.replaceAll("\\D", "");
            } else {
                // Se já está criptografado, mantém como está
                this.cpf = cpf;
            }
        } else {
            this.cpf = null;
        }
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public boolean isAtivo() {
        return ativo != null && ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
    
    public String getPerfil() {
        return perfil;
    }
    
    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }

    public String getResetToken() {
        return resetToken;
    }

    public void setResetToken(String resetToken) {
        this.resetToken = resetToken;
    }

    public LocalDateTime getResetTokenExpiry() {
        return resetTokenExpiry;
    }

    public void setResetTokenExpiry(LocalDateTime resetTokenExpiry) {
        this.resetTokenExpiry = resetTokenExpiry;
    }
}