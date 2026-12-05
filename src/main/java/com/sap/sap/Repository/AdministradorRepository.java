package com.sap.sap.Repository;



import com.sap.sap.Entity.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdministradorRepository extends JpaRepository<Administrador, Long> {
    
    // Buscar por CPF exato
    Optional<Administrador> findByCpf(String cpf);


    // Buscar por Email - pode retornar lista ou Optional
    List<Administrador> findByEmail(String email);
    
    // Buscar ignorando pontos e traços (usando query nativa)
    @Query(value = "SELECT * FROM administradores WHERE REPLACE(REPLACE(cpf, '.', ''), '-', '') = :cpfLimpo", nativeQuery = true)
    Optional<Administrador> findByCpfIgnoringFormat(@Param("cpfLimpo") String cpfLimpo);

}