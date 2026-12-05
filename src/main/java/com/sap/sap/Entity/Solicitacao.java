package com.sap.sap.Entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

import com.sap.sap.Security.EncryptionUtil;

@Entity
@Table(name = "solicitacao", 
       indexes = {
           @Index(name = "idx_solicitacao_tipo_id", columnList = "tipo, id DESC"),
           @Index(name = "idx_solicitacao_protocolo", columnList = "protocolo", unique = true),
           @Index(name = "idx_solicitacao_data_hora", columnList = "dataHora"),
           @Index(name = "idx_solicitacao_email", columnList = "email"),
           @Index(name = "idx_solicitacao_tipo_data", columnList = "tipo, dataHora DESC"),
           @Index(name = "idx_solicitacao_cpf", columnList = "cpf"),
           @Index(name = "idx_solicitacao_status", columnList = "status")
       })
public class Solicitacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String protocolo;

    private String nome;
    private String cpf;
    private String email;
    private String telefone;
    private String cep;
    private String endereco;
    private String bairro;
    private String municipio;
    private String tipo;
    private String respemail;
    private LocalDateTime dataHora;

    @Column(length = 200)
    private String comentarioUsuario;
    
    @Column(length = 200)
    private String comentarioResp;

    @Column(length = 500)
    private String caminhoArquivoZip;
    
    @Column(length = 50)
    private String status;

    // Getters e Setters
    public String getCaminhoArquivoZip() { return caminhoArquivoZip; }
    public void setCaminhoArquivoZip(String caminhoArquivoZip) { this.caminhoArquivoZip = caminhoArquivoZip; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProtocolo() { return protocolo; }
    public void setProtocolo(String protocolo) { this.protocolo = protocolo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    // CPF - criptografado
    public String getCpf() { return cpf; }
    
    public void setCpf(String cpf) { 
        if (cpf != null) {
            String cpfLimpo = cpf.replaceAll("[^0-9]", "");
            this.cpf = EncryptionUtil.encrypt(cpfLimpo);
        } else {
            this.cpf = null;
        }
    }
    
    // Método para obter CPF descriptografado (uso interno)
    public String getCpfDecrypted() {
        if (cpf == null) return null;
        return EncryptionUtil.decrypt(cpf);
    }
    
    // Método para obter CPF formatado (para exibição)
    public String getCpfFormatado() {
        String cpfDecrypted = getCpfDecrypted();
        if (cpfDecrypted == null || cpfDecrypted.length() != 11) {
            return cpfDecrypted;
        }
        return cpfDecrypted.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getCep() { return cep; }
    public void setCep(String cep) { 
        if (cep != null) {
            this.cep = cep.replaceAll("[^0-9]", "");
        } else {
            this.cep = null;
        }
    }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }

    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }

    public String getMunicipio() { return municipio; }
    public void setMunicipio(String municipio) { this.municipio = municipio; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getRespemail() { return respemail; }
    public void setRespemail(String respemail) { this.respemail = respemail; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
    
    public String getComentarioUsuario() { return comentarioUsuario; }
    public void setComentarioUsuario(String comentarioUsuario) { 
        if (comentarioUsuario != null && comentarioUsuario.length() > 200) {
            this.comentarioUsuario = comentarioUsuario.substring(0, 200);
        } else {
            this.comentarioUsuario = comentarioUsuario;
        }
    }
    
    public String getComentarioResp() { return comentarioResp; }
    public void setComentarioResp(String comentarioResp) { 
        if (comentarioResp != null && comentarioResp.length() > 200) {
            this.comentarioResp = comentarioResp.substring(0, 200);
        } else {
            this.comentarioResp = comentarioResp;
        }
    }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { 
        if (status != null && status.length() > 50) {
            this.status = status.substring(0, 50);
        } else {
            this.status = status;
        }
    }
}