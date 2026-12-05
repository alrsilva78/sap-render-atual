package com.sap.sap.Dto;


import java.time.LocalDateTime;

public class RelatorioRequestDTO {
    private LocalDateTime dataInicio;
    private LocalDateTime dataFim;
    private String tipo;
    private String status;
    private String bairro;
    
    // Getters e Setters
    public LocalDateTime getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDateTime dataInicio) { this.dataInicio = dataInicio; }
    
    public LocalDateTime getDataFim() { return dataFim; }
    public void setDataFim(LocalDateTime dataFim) { this.dataFim = dataFim; }
    
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
}