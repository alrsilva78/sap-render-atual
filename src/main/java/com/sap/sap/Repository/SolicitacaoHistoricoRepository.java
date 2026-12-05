// src/main/java/com/sap/sap/repository/SolicitacaoHistoricoRepository.java
package com.sap.sap.Repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sap.sap.Entity.SolicitacaoHistorico;

import java.util.List;

@Repository
public interface SolicitacaoHistoricoRepository extends JpaRepository<SolicitacaoHistorico, Long> {
    
    List<SolicitacaoHistorico> findByProtocoloOrderByDataHoraAsc(String protocolo);
    
    List<SolicitacaoHistorico> findByProtocoloOrderByDataHoraDesc(String protocolo);
    
    List<SolicitacaoHistorico> findByProtocolo(String protocolo);
    
    @Query("SELECT h FROM SolicitacaoHistorico h WHERE h.protocolo = :protocolo ORDER BY h.dataHora DESC")
    List<SolicitacaoHistorico> findHistoricoByProtocolo(@Param("protocolo") String protocolo);
    
    void deleteByProtocolo(String protocolo);
}