package com.sap.sap.Entity;


import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "solicitacoes_historico")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolicitacaoHistorico {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String protocolo;
    
    @Column(nullable = false)
    private LocalDateTime dataHora;
    
    @Column(nullable = false)
    private String status;
    
    @Column(length = 500)
    private String observacao;
    
    private String tipo; // "criacao", "atualizacao", "conclusao", "cancelamento"
}