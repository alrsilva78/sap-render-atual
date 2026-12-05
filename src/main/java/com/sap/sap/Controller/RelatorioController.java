// src/main/java/com/sap/sap/controller/RelatorioController.java
package com.sap.sap.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sap.sap.Dto.RelatorioRequestDTO;
import com.sap.sap.Dto.ResumoRelatorioDTO;
import com.sap.sap.Dto.SolicitacaoRelatorioDTO;
import com.sap.sap.Service.RelatorioService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/relatorio")
@CrossOrigin(origins = "*")
public class RelatorioController {
    
    @Autowired
    private RelatorioService relatorioService;
    
    @GetMapping("/solicitacoes")
    public ResponseEntity<Page<SolicitacaoRelatorioDTO>> getSolicitacoes(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String bairro,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "dataHora") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort.Direction direction = Sort.Direction.fromString(sortDir);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        RelatorioRequestDTO request = new RelatorioRequestDTO();
        request.setDataInicio(dataInicio);
        request.setDataFim(dataFim);
        request.setTipo(tipo);
        request.setStatus(status);
        request.setBairro(bairro);
        
        return ResponseEntity.ok(relatorioService.getSolicitacoesComFiltros(request, pageable));
    }
    
    @GetMapping("/resumo")
    public ResponseEntity<ResumoRelatorioDTO> getResumo(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String bairro) {
        
        RelatorioRequestDTO request = new RelatorioRequestDTO();
        request.setDataInicio(dataInicio);
        request.setDataFim(dataFim);
        request.setTipo(tipo);
        request.setStatus(status);
        request.setBairro(bairro);
        
        return ResponseEntity.ok(relatorioService.getResumoComFiltros(request));
    }
    
    @GetMapping("/tipos")
    public ResponseEntity<List<String>> getTiposDisponiveis() {
        return ResponseEntity.ok(relatorioService.getTiposDisponiveis());
    }
    
    @GetMapping("/status")
    public ResponseEntity<List<String>> getStatusDisponiveis() {
        return ResponseEntity.ok(relatorioService.getStatusDisponiveis());
    }
    
    @GetMapping("/bairros")
    public ResponseEntity<List<String>> getBairrosDisponiveis() {
        return ResponseEntity.ok(relatorioService.getBairrosDisponiveis());
    }
    
    @GetMapping("/exportar")
    public ResponseEntity<byte[]> exportarRelatorio(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String bairro) {
        
        RelatorioRequestDTO request = new RelatorioRequestDTO();
        request.setDataInicio(dataInicio);
        request.setDataFim(dataFim);
        request.setTipo(tipo);
        request.setStatus(status);
        request.setBairro(bairro);
        
        byte[] arquivo = relatorioService.exportarRelatorio(request);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=relatorio_solicitacoes.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(arquivo);
    }
}