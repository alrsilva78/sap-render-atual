package com.sap.sap.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sap.sap.Entity.Solicitacao;
import com.sap.sap.Entity.SolicitacaoHistorico;
import com.sap.sap.Repository.SolicitacaoHistoricoRepository;
import com.sap.sap.Repository.SolicitacaoRepository;

@Service
public class SolicitacaoService {

    @Autowired
    private SolicitacaoRepository solicitacaoRepository;
    
    @Autowired
    private SolicitacaoHistoricoRepository historicoRepository;  

    // Método para salvar solicitação
    public Solicitacao salvarSolicitacao(Solicitacao solicitacao) {
        String protocolo = gerarProtocolo();
        solicitacao.setProtocolo(protocolo);
        solicitacao.setDataHora(LocalDateTime.now());
        solicitacao.setStatus("Aberto");
        return solicitacaoRepository.save(solicitacao);
    }
    
    // Método para atualizar solicitação
    public Solicitacao atualizarSolicitacao(Solicitacao solicitacao) {
        return solicitacaoRepository.save(solicitacao);
    }
    
    // Método para deletar solicitação
    public void deletarSolicitacao(Long id) {
        solicitacaoRepository.deleteById(id);
    }
    
    // Método para buscar por CPF
    public List<Solicitacao> buscarPorCpf(String cpf) {
        return solicitacaoRepository.findByCpf(cpf);
    }
    
    // Método para buscar por protocolo
    public Optional<Solicitacao> buscarPorProtocolo(String protocolo) {
        return solicitacaoRepository.findByProtocolo(protocolo);
    }
    
    // ============================================
    // MÉTODOS PARA HISTÓRICO
    // ============================================
    
    // Salvar entrada no histórico
    public void salvarHistorico(SolicitacaoHistorico historico) {
        historicoRepository.save(historico);  // Agora usa o repository correto
    }
    
    // Buscar histórico por protocolo
    public List<SolicitacaoHistorico> buscarHistoricoPorProtocolo(String protocolo) {
        return historicoRepository.findByProtocoloOrderByDataHoraAsc(protocolo);
    }
    
    // Método utilitário para registrar mudança de status
    public void registrarMudancaStatus(String protocolo, String novoStatus, String observacao, String tipo) {
        SolicitacaoHistorico historico = new SolicitacaoHistorico();
        historico.setProtocolo(protocolo);
        historico.setDataHora(LocalDateTime.now());
        historico.setStatus(novoStatus);
        historico.setObservacao(observacao);
        historico.setTipo(tipo);
        historicoRepository.save(historico);
    }
    
    // Método para gerar protocolo único
    private String gerarProtocolo() {
        String ano = String.valueOf(LocalDateTime.now().getYear());
        String aleatorio = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return ano + "-" + aleatorio;
    }
    // Adicione este método no SolicitacaoService.java
public List<Solicitacao> listarTodas() {
    return solicitacaoRepository.findAll();
}
// Adicione este método no SolicitacaoService.java
public Solicitacao atualizarStatusComentario(Long id, String protocolo, String status, String comentarioResp) {
    // Buscar a solicitação pelo ID
    Solicitacao solicitacao = solicitacaoRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Solicitação não encontrada com id: " + id));
    
    // Atualizar os campos
    solicitacao.setStatus(status);
    solicitacao.setComentarioResp(comentarioResp);
    
    // Registrar no histórico
    SolicitacaoHistorico historico = new SolicitacaoHistorico();
    historico.setProtocolo(protocolo);
    historico.setDataHora(LocalDateTime.now());
    historico.setStatus(status);
    historico.setObservacao(comentarioResp);
    historico.setTipo("atualizacao_admin");
    historicoRepository.save(historico);
    
    // Salvar e retornar a solicitação atualizada
    return solicitacaoRepository.save(solicitacao);
}
// No arquivo SolicitacaoService.java
public void registrarHistorico(Solicitacao solicitacao, String novoStatus, String observacao) {
    SolicitacaoHistorico historico = new SolicitacaoHistorico();
    historico.setProtocolo(solicitacao.getProtocolo());
    historico.setDataHora(LocalDateTime.now());
    historico.setStatus(novoStatus);
    historico.setObservacao(observacao);
    historico.setTipo("atualizacao");
    salvarHistorico(historico);
}
// Adicione este método na classe SolicitacaoService

public Optional<Solicitacao> buscarPorId(Long id) {
    return solicitacaoRepository.findById(id);
}
}