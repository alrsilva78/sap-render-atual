package com.sap.sap.Dto;



import java.time.LocalDateTime;


public class SolicitacaoRelatorioDTO {
    private Long id;
    private String protocolo;
    private String nome;
    private String cpf;
    private String bairro;
    private String tipo;
    private String status;
    private LocalDateTime dataHora;
    private String comentarioUsuario;
    
    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getProtocolo() { return protocolo; }
    public void setProtocolo(String protocolo) { this.protocolo = protocolo; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
    
    public String getComentarioUsuario() { return comentarioUsuario; }
    public void setComentarioUsuario(String comentarioUsuario) { this.comentarioUsuario = comentarioUsuario; }
}