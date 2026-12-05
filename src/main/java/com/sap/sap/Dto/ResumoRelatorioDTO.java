package com.sap.sap.Dto;
// ResumoRelatorioDTO.java

import java.util.Map;

public class ResumoRelatorioDTO {
    private long totalSolicitacoes;
    private long totalConcluidas;
    private long totalPendentes;
    private long totalEmAndamento;
    private Map<String, Long> solicitacoesPorTipo;
    private Map<String, Long> solicitacoesPorStatus;
    private Map<String, Long> solicitacoesPorBairro;
    private double percentualConclusao;
    
    // Getters e Setters
    public long getTotalSolicitacoes() { return totalSolicitacoes; }
    public void setTotalSolicitacoes(long totalSolicitacoes) { this.totalSolicitacoes = totalSolicitacoes; }
    
    public long getTotalConcluidas() { return totalConcluidas; }
    public void setTotalConcluidas(long totalConcluidas) { this.totalConcluidas = totalConcluidas; }
    
    public long getTotalPendentes() { return totalPendentes; }
    public void setTotalPendentes(long totalPendentes) { this.totalPendentes = totalPendentes; }
    
    public long getTotalEmAndamento() { return totalEmAndamento; }
    public void setTotalEmAndamento(long totalEmAndamento) { this.totalEmAndamento = totalEmAndamento; }
    
    public Map<String, Long> getSolicitacoesPorTipo() { return solicitacoesPorTipo; }
    public void setSolicitacoesPorTipo(Map<String, Long> solicitacoesPorTipo) { this.solicitacoesPorTipo = solicitacoesPorTipo; }
    
    public Map<String, Long> getSolicitacoesPorStatus() { return solicitacoesPorStatus; }
    public void setSolicitacoesPorStatus(Map<String, Long> solicitacoesPorStatus) { this.solicitacoesPorStatus = solicitacoesPorStatus; }
    
    public Map<String, Long> getSolicitacoesPorBairro() { return solicitacoesPorBairro; }
    public void setSolicitacoesPorBairro(Map<String, Long> solicitacoesPorBairro) { this.solicitacoesPorBairro = solicitacoesPorBairro; }
    
    public double getPercentualConclusao() { return percentualConclusao; }
    public void setPercentualConclusao(double percentualConclusao) { this.percentualConclusao = percentualConclusao; }
}