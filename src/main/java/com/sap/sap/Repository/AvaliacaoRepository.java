// src/main/java/com/sap/sap/Repository/AvaliacaoRepository.java
package com.sap.sap.Repository;

import com.sap.sap.Entity.Avaliacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {
    Optional<Avaliacao> findByProtocolo(String protocolo);
    boolean existsByProtocolo(String protocolo);
}