// DashboardRegionalController.java - VERSÃO SIMPLIFICADA (SEM MAPA)
package com.sap.sap.Controller;

import com.sap.sap.Entity.Solicitacao;
import com.sap.sap.Service.SolicitacaoService;
import com.sap.sap.Service.ViaCepService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = {
    "http://localhost:3000",
    "http://127.0.0.1:3000",
    "https://sap-app-2r31.onrender.com"
})
public class DashboardRegionalController {

    @Autowired
    private SolicitacaoService solicitacaoService;
    
    @Autowired
    private ViaCepService viaCepService;

    @GetMapping("/dados-regionais")
    public ResponseEntity<Map<String, Object>> getDadosRegionais() {
        
        System.out.println("=== DashboardRegionalController - dados-regionais CHAMADO ===");
        
        List<Solicitacao> todasSolicitacoes = solicitacaoService.listarTodas();
        System.out.println("Total de solicitações: " + (todasSolicitacoes != null ? todasSolicitacoes.size() : 0));
        
        if (todasSolicitacoes == null || todasSolicitacoes.isEmpty()) {
            System.out.println("⚠️ Nenhuma solicitação encontrada!");
            Map<String, Object> responseVazio = new HashMap<>();
            responseVazio.put("regioes", new ArrayList<>());
            responseVazio.put("totalGeral", 0);
            responseVazio.put("totalConcluidos", 0);
            responseVazio.put("percentualGeralConclusao", 0.0);
            return ResponseEntity.ok(responseVazio);
        }
        
        // Agrupar solicitações por região/bairro
        Map<String, List<Solicitacao>> solicitacoesPorRegiao = new HashMap<>();
        Map<String, Map<String, Long>> tiposPorRegiao = new HashMap<>();
        Map<String, Long> concluidosPorRegiao = new HashMap<>();
        Map<String, Long> pendentesPorRegiao = new HashMap<>();
        
        for (Solicitacao s : todasSolicitacoes) {
            String regiao = obterBairroReal(s);
            
            solicitacoesPorRegiao.computeIfAbsent(regiao, k -> new ArrayList<>()).add(s);
            tiposPorRegiao.computeIfAbsent(regiao, k -> new HashMap<>());
            String tipo = s.getTipo() != null ? s.getTipo() : "Outros";
            tiposPorRegiao.get(regiao).merge(tipo, 1L, Long::sum);
            
            boolean isConcluido = s.getStatus() != null && 
                (s.getStatus().equalsIgnoreCase("CONCLUIDO") || 
                 s.getStatus().equalsIgnoreCase("FINALIZADO") ||
                 s.getStatus().equalsIgnoreCase("CONCLUÍDO") ||
                 s.getStatus().equalsIgnoreCase("ATENDIDA"));
            
            if (isConcluido) {
                concluidosPorRegiao.merge(regiao, 1L, Long::sum);
            } else {
                pendentesPorRegiao.merge(regiao, 1L, Long::sum);
            }
        }
        
        // Construir resposta
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> dadosRegioes = new ArrayList<>();
        
        for (Map.Entry<String, List<Solicitacao>> entry : solicitacoesPorRegiao.entrySet()) {
            String regiao = entry.getKey();
            List<Solicitacao> solicitacoes = entry.getValue();
            Map<String, Long> tipos = tiposPorRegiao.get(regiao);
            
            Map<String, Object> regiaoData = new HashMap<>();
            regiaoData.put("nome", regiao);
            regiaoData.put("total", (long) solicitacoes.size());
            regiaoData.put("concluidos", concluidosPorRegiao.getOrDefault(regiao, 0L));
            regiaoData.put("pendentes", pendentesPorRegiao.getOrDefault(regiao, 0L));
            regiaoData.put("tipos", tipos);
            
            double percentualConclusao = (solicitacoes.size() > 0) ? 
                (concluidosPorRegiao.getOrDefault(regiao, 0L) * 100.0 / solicitacoes.size()) : 0.0;
            regiaoData.put("percentualConclusao", Math.round(percentualConclusao * 10) / 10.0);
            
            dadosRegioes.add(regiaoData);
        }
        
        // Ordenar por total de solicitações (decrescente)
        dadosRegioes.sort((a, b) -> Long.compare((Long) b.get("total"), (Long) a.get("total")));
        
        long totalGeral = todasSolicitacoes.size();
        long totalConcluidos = concluidosPorRegiao.values().stream().mapToLong(Long::longValue).sum();
        double percentualGeralConclusao = (totalGeral > 0) ? (totalConcluidos * 100.0 / totalGeral) : 0.0;
        
        response.put("regioes", dadosRegioes);
        response.put("totalGeral", totalGeral);
        response.put("totalConcluidos", totalConcluidos);
        response.put("percentualGeralConclusao", Math.round(percentualGeralConclusao * 10) / 10.0);
        
        System.out.println("✅ Resposta preparada com sucesso!");
        System.out.println("📊 Total de regiões: " + dadosRegioes.size());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtém o bairro real da solicitação
     * Prioriza: CEP (via ViaCEP) > Bairro salvo > Extrair do endereço > Padrão
     */
    private String obterBairroReal(Solicitacao s) {
        try {
            String bairroViaCep = viaCepService.buscarBairroPorCep(s.getCep());
            if (bairroViaCep != null && !bairroViaCep.isEmpty()) {
                return bairroViaCep;
            }
        } catch (Exception e) {
            System.out.println("Erro ao buscar CEP: " + e.getMessage());
        }
        
        if (s.getBairro() != null && !s.getBairro().isEmpty()) {
            return s.getBairro();
        }
        
        if (s.getEndereco() != null && !s.getEndereco().isEmpty()) {
            String endereco = s.getEndereco();
            if (endereco.contains("Bairro:")) {
                int idx = endereco.indexOf("Bairro:") + 7;
                int fim = endereco.indexOf(",", idx);
                if (fim == -1) fim = endereco.length();
                return endereco.substring(idx, fim).trim();
            }
        }
        
        return "Bairro não identificado";
    }
}