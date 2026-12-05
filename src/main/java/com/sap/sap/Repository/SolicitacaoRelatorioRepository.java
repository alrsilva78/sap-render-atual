package com.sap.sap.Repository;

// SolicitacaoRelatorioRepository.java

import com.sap.sap.Entity.Solicitacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SolicitacaoRelatorioRepository extends JpaRepository<Solicitacao, Long> {
    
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
    
    @Query("SELECT s.tipo, COUNT(s) FROM Solicitacao s WHERE " +
           "(:dataInicio IS NULL OR s.dataHora >= :dataInicio) AND " +
           "(:dataFim IS NULL OR s.dataHora <= :dataFim) " +
           "GROUP BY s.tipo")
    List<Object[]> countByTipoComFiltros(@Param("dataInicio") LocalDateTime dataInicio,
                                          @Param("dataFim") LocalDateTime dataFim);
    
    @Query("SELECT s.status, COUNT(s) FROM Solicitacao s WHERE " +
           "(:dataInicio IS NULL OR s.dataHora >= :dataInicio) AND " +
           "(:dataFim IS NULL OR s.dataHora <= :dataFim) " +
           "GROUP BY s.status")
    List<Object[]> countByStatusComFiltros(@Param("dataInicio") LocalDateTime dataInicio,
                                            @Param("dataFim") LocalDateTime dataFim);
    
    @Query("SELECT s.bairro, COUNT(s) FROM Solicitacao s WHERE " +
           "(:dataInicio IS NULL OR s.dataHora >= :dataInicio) AND " +
           "(:dataFim IS NULL OR s.dataHora <= :dataFim) " +
           "GROUP BY s.bairro")
    List<Object[]> countByBairroComFiltros(@Param("dataInicio") LocalDateTime dataInicio,
                                            @Param("dataFim") LocalDateTime dataFim);
}