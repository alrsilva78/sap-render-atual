// src/main/java/com/sap/sap/service/RelatorioService.java
package com.sap.sap.Service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.sap.sap.Dto.RelatorioRequestDTO;
import com.sap.sap.Dto.ResumoRelatorioDTO;
import com.sap.sap.Dto.SolicitacaoRelatorioDTO;
import com.sap.sap.Entity.Solicitacao;
import com.sap.sap.Repository.SolicitacaoRepository;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RelatorioService {
    
    @Autowired
    private SolicitacaoRepository solicitacaoRepository;
    
    public Page<SolicitacaoRelatorioDTO> getSolicitacoesComFiltros(RelatorioRequestDTO request, Pageable pageable) {
        try {
            List<Solicitacao> todasSolicitacoes = solicitacaoRepository.findAll();
            
            List<Solicitacao> filtradas = todasSolicitacoes.stream()
                    .filter(s -> request.getDataInicio() == null || 
                                (s.getDataHora() != null && !s.getDataHora().isBefore(request.getDataInicio())))
                    .filter(s -> request.getDataFim() == null || 
                                (s.getDataHora() != null && !s.getDataHora().isAfter(request.getDataFim())))
                    .filter(s -> request.getTipo() == null || request.getTipo().isEmpty() ||
                                (s.getTipo() != null && s.getTipo().equalsIgnoreCase(request.getTipo())))
                    .filter(s -> request.getStatus() == null || request.getStatus().isEmpty() ||
                                (s.getStatus() != null && s.getStatus().equalsIgnoreCase(request.getStatus())))
                    .filter(s -> request.getBairro() == null || request.getBairro().isEmpty() ||
                                (s.getBairro() != null && s.getBairro().equalsIgnoreCase(request.getBairro())))
                    .collect(Collectors.toList());
            
            // Ordenar
            if (pageable.getSort().isSorted()) {
                Comparator<Solicitacao> comparator = null;
                for (Sort.Order order : pageable.getSort()) {
                    String property = order.getProperty();
                    boolean ascending = order.isAscending();
                    
                    if ("protocolo".equals(property)) {
                        comparator = ascending ? 
                            Comparator.comparing(Solicitacao::getProtocolo, Comparator.nullsLast(Comparator.naturalOrder())) :
                            Comparator.comparing(Solicitacao::getProtocolo, Comparator.nullsLast(Comparator.reverseOrder()));
                    } else if ("dataHora".equals(property)) {
                        comparator = ascending ? 
                            Comparator.comparing(Solicitacao::getDataHora, Comparator.nullsLast(Comparator.naturalOrder())) :
                            Comparator.comparing(Solicitacao::getDataHora, Comparator.nullsLast(Comparator.reverseOrder()));
                    }
                }
                
                if (comparator != null) {
                    filtradas.sort(comparator);
                } else {
                    filtradas.sort(Comparator.comparing(Solicitacao::getDataHora, Comparator.nullsLast(Comparator.reverseOrder())));
                }
            } else {
                filtradas.sort(Comparator.comparing(Solicitacao::getDataHora, Comparator.nullsLast(Comparator.reverseOrder())));
            }
            
            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), filtradas.size());
            List<Solicitacao> paginated = start < end ? filtradas.subList(start, end) : new ArrayList<>();
            
            List<SolicitacaoRelatorioDTO> dtos = paginated.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return new PageImpl<>(dtos, pageable, filtradas.size());
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao buscar solicitações: " + e.getMessage());
        }
    }
    
    public ResumoRelatorioDTO getResumoComFiltros(RelatorioRequestDTO request) {
        try {
            List<Solicitacao> todasSolicitacoes = solicitacaoRepository.findAll();
            
            List<Solicitacao> solicitacoes = todasSolicitacoes.stream()
                    .filter(s -> request.getDataInicio() == null || 
                                (s.getDataHora() != null && !s.getDataHora().isBefore(request.getDataInicio())))
                    .filter(s -> request.getDataFim() == null || 
                                (s.getDataHora() != null && !s.getDataHora().isAfter(request.getDataFim())))
                    .filter(s -> request.getTipo() == null || request.getTipo().isEmpty() ||
                                (s.getTipo() != null && s.getTipo().equalsIgnoreCase(request.getTipo())))
                    .filter(s -> request.getStatus() == null || request.getStatus().isEmpty() ||
                                (s.getStatus() != null && s.getStatus().equalsIgnoreCase(request.getStatus())))
                    .filter(s -> request.getBairro() == null || request.getBairro().isEmpty() ||
                                (s.getBairro() != null && s.getBairro().equalsIgnoreCase(request.getBairro())))
                    .collect(Collectors.toList());
            
            ResumoRelatorioDTO resumo = new ResumoRelatorioDTO();
            resumo.setTotalSolicitacoes(solicitacoes.size());
            
            Map<String, Long> statusMap = new HashMap<>();
            Map<String, Long> tipoMap = new HashMap<>();
            Map<String, Long> bairroMap = new HashMap<>();
            
            long concluidas = 0;
            long pendentes = 0;
            long emAndamento = 0;
            
            for (Solicitacao s : solicitacoes) {
                String status = s.getStatus() != null ? s.getStatus() : "PENDENTE";
                String statusUpper = status.toUpperCase();
                
                statusMap.put(status, statusMap.getOrDefault(status, 0L) + 1);
                
                // Verificar várias formas de status concluído
                if (statusUpper.equals("CONCLUIDO") || 
                    statusUpper.equals("FINALIZADO") || 
                    statusUpper.equals("CONCLUÍDO") ||
                    statusUpper.equals("FECHADO") ||
                    statusUpper.equals("RESOLVIDO") ||
                    statusUpper.contains("CONCLU")) {
                    concluidas++;
                } else if (statusUpper.equals("EM_ANDAMENTO") || statusUpper.contains("ANDAMENTO")) {
                    emAndamento++;
                } else {
                    pendentes++;
                }
            }
            
            // Contagem por tipo
            for (Solicitacao s : solicitacoes) {
                String tipo = s.getTipo() != null ? s.getTipo() : "OUTROS";
                tipoMap.put(tipo, tipoMap.getOrDefault(tipo, 0L) + 1);
            }
            
            // Contagem por bairro
            for (Solicitacao s : solicitacoes) {
                String bairro = s.getBairro() != null ? s.getBairro() : "NÃO INFORMADO";
                bairroMap.put(bairro, bairroMap.getOrDefault(bairro, 0L) + 1);
            }
            
            resumo.setSolicitacoesPorStatus(statusMap);
            resumo.setSolicitacoesPorTipo(tipoMap);
            resumo.setSolicitacoesPorBairro(bairroMap);
            resumo.setTotalConcluidas(concluidas);
            resumo.setTotalPendentes(pendentes);
            resumo.setTotalEmAndamento(emAndamento);
            
            double percentual = solicitacoes.size() > 0 ? (concluidas * 100.0 / solicitacoes.size()) : 0;
            resumo.setPercentualConclusao(Math.round(percentual * 10) / 10.0);
            
            // Log para debug
            System.out.println("=== RESUMO RELATÓRIO ===");
            System.out.println("Total solicitações: " + solicitacoes.size());
            System.out.println("Concluídas: " + concluidas);
            System.out.println("Pendentes: " + pendentes);
            System.out.println("Em andamento: " + emAndamento);
            System.out.println("Percentual: " + resumo.getPercentualConclusao() + "%");
            System.out.println("Status encontrados: " + statusMap.keySet());
            System.out.println("========================");
            
            return resumo;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao gerar resumo: " + e.getMessage());
        }
    }
    
    public List<String> getTiposDisponiveis() {
        try {
            List<String> tipos = solicitacaoRepository.findAll().stream()
                    .map(Solicitacao::getTipo)
                    .filter(Objects::nonNull)
                    .filter(t -> !t.isEmpty())
                    .distinct()
                    .collect(Collectors.toList());
            
            if (tipos.isEmpty()) {
                return Arrays.asList("Iluminação", "Tapa Buraco", "Coleta de Lixo", "Saneamento", "Poda", "Limpeza", "Outros");
            }
            return tipos;
        } catch (Exception e) {
            return Arrays.asList("Iluminação", "Tapa Buraco", "Coleta de Lixo", "Saneamento", "Poda", "Limpeza", "Outros");
        }
    }
    
    public List<String> getStatusDisponiveis() {
        try {
            List<String> status = solicitacaoRepository.findAll().stream()
                    .map(Solicitacao::getStatus)
                    .filter(Objects::nonNull)
                    .filter(s -> !s.isEmpty())
                    .distinct()
                    .collect(Collectors.toList());
            
            if (status.isEmpty()) {
                return Arrays.asList("PENDENTE", "EM_ANDAMENTO", "CONCLUIDO", "CANCELADO");
            }
            return status;
        } catch (Exception e) {
            return Arrays.asList("PENDENTE", "EM_ANDAMENTO", "CONCLUIDO", "CANCELADO");
        }
    }
    
    public List<String> getBairrosDisponiveis() {
        try {
            List<String> bairros = solicitacaoRepository.findAll().stream()
                    .map(Solicitacao::getBairro)
                    .filter(Objects::nonNull)
                    .filter(b -> !b.isEmpty())
                    .distinct()
                    .collect(Collectors.toList());
            
            if (bairros.isEmpty()) {
                return Arrays.asList("Centro", "Heliópolis", "Vila Nova", "São Vicente", "Wona", "Areia Branca", "Lote XV");
            }
            return bairros;
        } catch (Exception e) {
            return Arrays.asList("Centro", "Heliópolis", "Vila Nova", "São Vicente", "Wona", "Areia Branca", "Lote XV");
        }
    }
    
    public byte[] exportarRelatorio(RelatorioRequestDTO request) {
        try {
            List<Solicitacao> todasSolicitacoes = solicitacaoRepository.findAll();
            
            List<Solicitacao> solicitacoes = todasSolicitacoes.stream()
                    .filter(s -> request.getDataInicio() == null || 
                                (s.getDataHora() != null && !s.getDataHora().isBefore(request.getDataInicio())))
                    .filter(s -> request.getDataFim() == null || 
                                (s.getDataHora() != null && !s.getDataHora().isAfter(request.getDataFim())))
                    .filter(s -> request.getTipo() == null || request.getTipo().isEmpty() ||
                                (s.getTipo() != null && s.getTipo().equalsIgnoreCase(request.getTipo())))
                    .filter(s -> request.getStatus() == null || request.getStatus().isEmpty() ||
                                (s.getStatus() != null && s.getStatus().equalsIgnoreCase(request.getStatus())))
                    .filter(s -> request.getBairro() == null || request.getBairro().isEmpty() ||
                                (s.getBairro() != null && s.getBairro().equalsIgnoreCase(request.getBairro())))
                    .collect(Collectors.toList());
            
            StringBuilder csv = new StringBuilder();
            csv.append("Protocolo,Nome,CPF,Bairro,Tipo,Status,Data/Hora,Comentário\n");
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            for (Solicitacao s : solicitacoes) {
                csv.append("\"").append(s.getProtocolo() != null ? escapeCSV(s.getProtocolo()) : "").append("\",");
                csv.append("\"").append(s.getNome() != null ? escapeCSV(s.getNome()) : "").append("\",");
                csv.append("\"").append(s.getCpf() != null ? escapeCSV(s.getCpf()) : "").append("\",");
                csv.append("\"").append(s.getBairro() != null ? escapeCSV(s.getBairro()) : "").append("\",");
                csv.append("\"").append(s.getTipo() != null ? escapeCSV(s.getTipo()) : "").append("\",");
                csv.append("\"").append(s.getStatus() != null ? s.getStatus() : "PENDENTE").append("\",");
                csv.append("\"").append(s.getDataHora() != null ? s.getDataHora().format(formatter) : "").append("\",");
                csv.append("\"").append(s.getComentarioUsuario() != null ? escapeCSV(s.getComentarioUsuario()) : "").append("\"\n");
            }
            
            return csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao exportar relatório: " + e.getMessage());
        }
    }
    
    private String escapeCSV(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }
    
    private SolicitacaoRelatorioDTO convertToDTO(Solicitacao s) {
        SolicitacaoRelatorioDTO dto = new SolicitacaoRelatorioDTO();
        dto.setId(s.getId());
        dto.setProtocolo(s.getProtocolo());
        dto.setNome(s.getNome());
        dto.setCpf(s.getCpf());
        dto.setBairro(s.getBairro());
        dto.setTipo(s.getTipo());
        dto.setStatus(s.getStatus() != null ? s.getStatus() : "PENDENTE");
        dto.setDataHora(s.getDataHora());
        dto.setComentarioUsuario(s.getComentarioUsuario());
        return dto;
    }
}