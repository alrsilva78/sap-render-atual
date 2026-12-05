// src/main/java/com/sap/sap/Controller/AvaliacaoConsultaController.java
package com.sap.sap.Controller;

import com.sap.sap.Entity.Avaliacao;
import com.sap.sap.Entity.Solicitacao;
import com.sap.sap.Repository.AvaliacaoRepository;
import com.sap.sap.Repository.SolicitacaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/admin/avaliacoes")
@CrossOrigin(origins = "*")
public class AvaliacaoConsultaController {

    @Autowired
    private AvaliacaoRepository avaliacaoRepository;

    @Autowired
    private SolicitacaoRepository solicitacaoRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardData() {
        try {
            Map<String, Object> response = new HashMap<>();
            
            // Buscar todas as solicitações
            List<Solicitacao> todasSolicitacoes = solicitacaoRepository.findAll();
            long totalProtocolos = todasSolicitacoes.size();
            long protocolosConcluidos = todasSolicitacoes.stream()
                    .filter(s -> "Concluído".equalsIgnoreCase(s.getStatus()) || 
                                  "concluído".equalsIgnoreCase(s.getStatus()))
                    .count();
            
            double percentualConcluidos = totalProtocolos > 0 ? 
                    (protocolosConcluidos * 100.0) / totalProtocolos : 0;
            
            // Buscar todas as avaliações
            List<Avaliacao> todasAvaliacoes = avaliacaoRepository.findAll();
            
            // Calcular média das avaliações
            double mediaAvaliacoes = todasAvaliacoes.stream()
                    .mapToInt(Avaliacao::getNota)
                    .average()
                    .orElse(0);
            
            // Contar total de cada nota (1 a 5)
            Map<Integer, Long> distribuicaoNotas = new HashMap<>();
            for (int i = 1; i <= 5; i++) {
                final int nota = i;
                long count = todasAvaliacoes.stream()
                        .filter(a -> a.getNota() == nota)
                        .count();
                distribuicaoNotas.put(i, count);
            }
            
            // Dados por bairro
            Map<String, Map<String, Object>> dadosBairros = new HashMap<>();
            
            for (Solicitacao solicitacao : todasSolicitacoes) {
                String bairro = solicitacao.getBairro();
                if (bairro == null || bairro.trim().isEmpty()) {
                    bairro = "Não informado";
                }
                
                dadosBairros.putIfAbsent(bairro, new HashMap<>());
                Map<String, Object> bairroData = dadosBairros.get(bairro);
                
                // Contagem total de protocolos
                bairroData.put("total", ((Long) bairroData.getOrDefault("total", 0L)) + 1);
                
                // Contagem de concluídos
                if ("Concluído".equalsIgnoreCase(solicitacao.getStatus()) || 
                    "concluído".equalsIgnoreCase(solicitacao.getStatus())) {
                    bairroData.put("concluidos", ((Long) bairroData.getOrDefault("concluidos", 0L)) + 1);
                }
                
                // Soma das avaliações para média
                Optional<Avaliacao> avaliacao = todasAvaliacoes.stream()
                        .filter(a -> a.getProtocolo().equals(solicitacao.getProtocolo()))
                        .findFirst();
                
                if (avaliacao.isPresent()) {
                    long somaNotas = (long) bairroData.getOrDefault("somaNotas", 0L);
                    somaNotas += avaliacao.get().getNota();
                    bairroData.put("somaNotas", somaNotas);
                    
                    long countAvaliacoes = (long) bairroData.getOrDefault("countAvaliacoes", 0L);
                    countAvaliacoes++;
                    bairroData.put("countAvaliacoes", countAvaliacoes);
                }
            }
            
            // Calcular percentual e média por bairro
            List<Map<String, Object>> bairrosList = new ArrayList<>();
            for (Map.Entry<String, Map<String, Object>> entry : dadosBairros.entrySet()) {
                Map<String, Object> bairroData = entry.getValue();
                long total = (long) bairroData.getOrDefault("total", 0L);
                long concluidos = (long) bairroData.getOrDefault("concluidos", 0L);
                long somaNotas = (long) bairroData.getOrDefault("somaNotas", 0L);
                long countAvaliacoes = (long) bairroData.getOrDefault("countAvaliacoes", 0L);
                
                double percentual = total > 0 ? (concluidos * 100.0) / total : 0;
                double media = countAvaliacoes > 0 ? (double) somaNotas / countAvaliacoes : 0;
                
                Map<String, Object> bairroInfo = new HashMap<>();
                bairroInfo.put("nome", entry.getKey());
                bairroInfo.put("total", total);
                bairroInfo.put("concluidos", concluidos);
                bairroInfo.put("percentualConcluidos", Math.round(percentual * 100) / 100.0);
                bairroInfo.put("mediaAvaliacao", Math.round(media * 100) / 100.0);
                bairroInfo.put("totalAvaliacoes", countAvaliacoes);
                
                bairrosList.add(bairroInfo);
            }
            
            // Ordenar bairros por nome
            bairrosList.sort((a, b) -> ((String) a.get("nome")).compareTo((String) b.get("nome")));
            
            response.put("totalProtocolos", totalProtocolos);
            response.put("protocolosConcluidos", protocolosConcluidos);
            response.put("percentualConcluidos", Math.round(percentualConcluidos * 100) / 100.0);
            response.put("mediaAvaliacoes", Math.round(mediaAvaliacoes * 100) / 100.0);
            response.put("distribuicaoNotas", distribuicaoNotas);
            response.put("bairros", bairrosList);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Erro ao carregar dados: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}