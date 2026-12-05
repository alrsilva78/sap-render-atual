// src/main/java/com/sap/sap/repository/SolicitacaoRepository.java
package com.sap.sap.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sap.sap.Entity.Solicitacao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SolicitacaoRepository extends JpaRepository<Solicitacao, Long> {
    
    // ===== MÉTODOS BÁSICOS =====
    Optional<Solicitacao> findByProtocolo(String protocolo);

    List<Solicitacao> findAll();
    
    List<Solicitacao> findByCpf(String cpf);
    
    List<Solicitacao> findByCpfOrderByDataHoraDesc(String cpf);
    
    Page<Solicitacao> findByCpf(String cpf, Pageable pageable);
    
    Page<Solicitacao> findByProtocoloContainingIgnoreCaseOrCpf(String protocolo, String cpf, Pageable pageable);
    
    long countByCpf(String cpf);
    
    // ===== MÉTODOS PARA RELATÓRIO =====
    @Query("SELECT s FROM Solicitacao s WHERE " +
           "(:dataInicio IS NULL OR s.dataHora >= :dataInicio) AND " +
           "(:dataFim IS NULL OR s.dataHora <= :dataFim) AND " +
           "(:tipo IS NULL OR s.tipo = :tipo) AND " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:bairro IS NULL OR s.bairro = :bairro)")
    Page<Solicitacao> findWithFilters(@Param("dataInicio") LocalDateTime dataInicio,
                                       @Param("dataFim") LocalDateTime dataFim,
                                       @Param("tipo") String tipo,
                                       @Param("status") String status,
                                       @Param("bairro") String bairro,
                                       Pageable pageable);
    
    @Query("SELECT s FROM Solicitacao s WHERE " +
           "(:dataInicio IS NULL OR s.dataHora >= :dataInicio) AND " +
           "(:dataFim IS NULL OR s.dataHora <= :dataFim) AND " +
           "(:tipo IS NULL OR s.tipo = :tipo) AND " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:bairro IS NULL OR s.bairro = :bairro)")
    List<Solicitacao> findAllWithFilters(@Param("dataInicio") LocalDateTime dataInicio,
                                          @Param("dataFim") LocalDateTime dataFim,
                                          @Param("tipo") String tipo,
                                          @Param("status") String status,
                                          @Param("bairro") String bairro);
    
    // ===== MÉTODOS PARA VALORES DISTINTOS =====
    @Query("SELECT DISTINCT s.tipo FROM Solicitacao s WHERE s.tipo IS NOT NULL AND s.tipo != ''")
    List<String> findDistinctTipos();
    
    @Query("SELECT DISTINCT s.status FROM Solicitacao s WHERE s.status IS NOT NULL AND s.status != ''")
    List<String> findDistinctStatus();
    
    @Query("SELECT DISTINCT s.bairro FROM Solicitacao s WHERE s.bairro IS NOT NULL AND s.bairro != ''")
    List<String> findDistinctBairros();
    
    // ===== MÉTODOS PARA ESTATÍSTICAS =====
    @Query("SELECT COUNT(s) FROM Solicitacao s WHERE s.status = 'CONCLUIDO'")
    long countByStatusConcluido();
    
    @Query("SELECT COUNT(s) FROM Solicitacao s WHERE s.status = 'PENDENTE'")
    long countByStatusPendente();
    
    @Query("SELECT COUNT(s) FROM Solicitacao s WHERE s.status = 'EM_ANDAMENTO'")
    long countByStatusEmAndamento();
    
    @Query("SELECT COUNT(s) FROM Solicitacao s WHERE s.dataHora BETWEEN :inicio AND :fim")
    long countByDataHoraBetween(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}