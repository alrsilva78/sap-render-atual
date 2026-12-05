package com.sap.sap.Entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "avaliacao", 
       indexes = {
           @Index(name = "idx_avaliacao_protocolo", columnList = "protocolo", unique = true),
           @Index(name = "idx_avaliacao_data", columnList = "dataAvaliacao")
       })
public class Avaliacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String protocolo;

    @Column(nullable = false)
    private Integer nota; // 1 a 5 estrelas

    private String comentario;

    @Column(nullable = false)
    private LocalDateTime dataAvaliacao;

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProtocolo() { return protocolo; }
    public void setProtocolo(String protocolo) { this.protocolo = protocolo; }

    public Integer getNota() { return nota; }
    public void setNota(Integer nota) { 
        if (nota != null && nota >= 1 && nota <= 5) {
            this.nota = nota;
        } else {
            this.nota = null;
        }
    }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }

    public LocalDateTime getDataAvaliacao() { return dataAvaliacao; }
    public void setDataAvaliacao(LocalDateTime dataAvaliacao) { this.dataAvaliacao = dataAvaliacao; }
}