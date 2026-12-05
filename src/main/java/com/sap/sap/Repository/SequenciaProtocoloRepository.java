package com.sap.sap.Repository;

import com.sap.sap.Entity.SequenciaProtocolo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface SequenciaProtocoloRepository extends JpaRepository<SequenciaProtocolo, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SequenciaProtocolo s WHERE s.prefixo = :prefixo")
    SequenciaProtocolo findForUpdateByPrefixo(@Param("prefixo") String prefixo);
}