package com.sap.sap.Dto;



// Se criar em um package DTO, use: package com.sap.sap.DTO;

public class AtualizarSolicitacaoRequest {
    private Long id;
    private String protocolo;
    private String status;
    private String comentarioResp;
    
    // Construtores
    public AtualizarSolicitacaoRequest() {}
    
    public AtualizarSolicitacaoRequest(Long id, String protocolo, String status, String comentarioResp) {
        this.id = id;
        this.protocolo = protocolo;
        this.status = status;
        this.comentarioResp = comentarioResp;
    }
    
    // Getters e Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getProtocolo() {
        return protocolo;
    }
    
    public void setProtocolo(String protocolo) {
        this.protocolo = protocolo;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getComentarioResp() {
        return comentarioResp;
    }
    
    public void setComentarioResp(String comentarioResp) {
        this.comentarioResp = comentarioResp;
    }
}