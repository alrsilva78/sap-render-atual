// src/main/java/com/sap/sap/Controller/AvaliacaoController.java
package com.sap.sap.Controller;

import com.sap.sap.Entity.Avaliacao;
import com.sap.sap.Repository.AvaliacaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/home/solicitacoes")
@CrossOrigin(origins = "*")
public class AvaliacaoController {

    @Autowired
    private AvaliacaoRepository avaliacaoRepository;

    @PostMapping("/avaliacao/{protocolo}")
    public ResponseEntity<?> salvarAvaliacao(
            @PathVariable String protocolo,
            @RequestBody Map<String, Object> avaliacaoData) {
        
        try {
            // Converte a nota para Integer (pode vir como Integer ou Double)
            Number notaNumber = (Number) avaliacaoData.get("nota");
            Integer nota = notaNumber != null ? notaNumber.intValue() : null;
            String comentario = (String) avaliacaoData.get("comentario");

            if (nota == null || nota < 1 || nota > 5) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Nota inválida. Deve ser entre 1 e 5.");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            // Verificar se já existe avaliação para este protocolo
            Avaliacao avaliacao = avaliacaoRepository.findByProtocolo(protocolo)
                .orElse(new Avaliacao());
            
            avaliacao.setProtocolo(protocolo);
            avaliacao.setNota(nota);
            avaliacao.setComentario(comentario != null ? comentario : "");
            avaliacao.setDataAvaliacao(LocalDateTime.now());
            
            avaliacaoRepository.save(avaliacao);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Avaliação salva com sucesso!");
            response.put("nota", nota);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Erro ao salvar avaliação: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    @GetMapping("/avaliacao/{protocolo}")
    public ResponseEntity<?> buscarAvaliacao(@PathVariable String protocolo) {
        java.util.Optional<Avaliacao> avaliacao = avaliacaoRepository.findByProtocolo(protocolo);
        
        if (avaliacao.isPresent()) {
            Avaliacao a = avaliacao.get();
            Map<String, Object> response = new HashMap<>();
            response.put("existe", true);
            response.put("nota", a.getNota());
            response.put("comentario", a.getComentario());
            response.put("dataAvaliacao", a.getDataAvaliacao());
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("existe", false);
            return ResponseEntity.ok(response);
        }
    }
}