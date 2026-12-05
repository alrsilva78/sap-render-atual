// SolicitacaoController.java - Versão com suporte a múltiplas imagens
package com.sap.sap.Controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sap.sap.Dto.AtualizarSolicitacaoRequest;
import com.sap.sap.Entity.Solicitacao;
import com.sap.sap.Entity.SolicitacaoHistorico;
import com.sap.sap.Repository.SolicitacaoRepository;
import com.sap.sap.Security.EncryptionUtil;
import com.sap.sap.Service.EmailService;
import com.sap.sap.Service.SolicitacaoService;

@RestController
@RequestMapping("/home/solicitacoes")
public class SolicitacaoController {

    @Autowired
    private SolicitacaoService solicitacaoService;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private SolicitacaoRepository solicitacaoRepository;
    
    @Value("${upload.dir:D:\\arquivos}")
    private String UPLOAD_DIR;
    
    private static final List<String> EXTENSOES_PERMITIDAS = List.of("image/jpeg", "image/jpg", "image/png", "image/heic", "image/heif");
    private static final int MAX_IMAGENS = 3;
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    // ============================================
    // ENDPOINT PARA CRIAR SOLICITAÇÃO
    // ============================================
    @PostMapping
    @CrossOrigin(origins = {"${client.host}", "${client.host2}", "${client.host3}"})
    public ResponseEntity<?> criarSolicitacao(
            @RequestPart("solicitacao") String solicitacaoJson,
            @RequestParam(value = "quantidade_arquivos", required = false, defaultValue = "0") int quantidadeArquivos,
            @RequestPart(value = "arquivo_0", required = false) MultipartFile arquivo0,
            @RequestPart(value = "arquivo_1", required = false) MultipartFile arquivo1,
            @RequestPart(value = "arquivo_2", required = false) MultipartFile arquivo2) {
        
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            ObjectMapper mapper = new ObjectMapper();
            Solicitacao solicitacao = mapper.readValue(solicitacaoJson, Solicitacao.class);
            
            List<MultipartFile> arquivos = new ArrayList<>();
            if (arquivo0 != null && !arquivo0.isEmpty()) arquivos.add(arquivo0);
            if (arquivo1 != null && !arquivo1.isEmpty()) arquivos.add(arquivo1);
            if (arquivo2 != null && !arquivo2.isEmpty()) arquivos.add(arquivo2);
            
            if (arquivos.size() > MAX_IMAGENS) {
                return ResponseEntity.badRequest().body("Máximo de " + MAX_IMAGENS + " imagens permitidas");
            }
            
            for (MultipartFile arquivo : arquivos) {
                String contentType = arquivo.getContentType();
                String fileName = arquivo.getOriginalFilename();
                
                if (fileName == null || contentType == null || !EXTENSOES_PERMITIDAS.contains(contentType.toLowerCase())) {
                    return ResponseEntity.badRequest().body("Arquivo \"" + fileName + "\" não é suportado. Use apenas JPEG, PNG ou HEIC");
                }
                
                if (arquivo.getSize() > MAX_FILE_SIZE) {
                    return ResponseEntity.badRequest().body("Arquivo \"" + fileName + "\" excede 10MB");
                }
            }
            
            String emailResponsavel = "";
            switch (solicitacao.getTipo().toLowerCase()) {
                case "iluminação pública":
                case "iluminacao publica":
                case "iluminacao":
                    emailResponsavel = "teste.iluminacao@com";
                    break;
                case "asfalto":
                    emailResponsavel = "teste.asfalto@com";
                    break;
                case "tapa buraco":
                    emailResponsavel = "teste.tapaburaco@com";
                    break;
                case "coleta de lixo":
                case "coleta lixo":
                    emailResponsavel = "teste.coletalixo@com";
                    break;
                case "saneamento":
                    emailResponsavel = "teste.saneamento@com";
                    break;
                default:
                    emailResponsavel = "teste.geral@com";
                    break;
            }
            
            solicitacao.setRespemail(emailResponsavel);
            Solicitacao nova = solicitacaoService.salvarSolicitacao(solicitacao);
            
            List<String> caminhosArquivos = new ArrayList<>();
            for (int i = 0; i < arquivos.size(); i++) {
                MultipartFile arquivo = arquivos.get(i);
                String protocolo = nova.getProtocolo();
                String extensao = obterExtensao(arquivo.getOriginalFilename());
                String nomeArquivoProtocolo = protocolo + "_" + i + extensao;
                
                Path filePath = uploadPath.resolve(nomeArquivoProtocolo);
                
                if (Files.exists(filePath)) {
                    String timestamp = String.valueOf(System.currentTimeMillis());
                    nomeArquivoProtocolo = protocolo + "_" + i + "_" + timestamp + extensao;
                    filePath = uploadPath.resolve(nomeArquivoProtocolo);
                }
                
                Files.copy(arquivo.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                caminhosArquivos.add(filePath.toString());
            }
            
            if (!caminhosArquivos.isEmpty()) {
                ObjectMapper jsonMapper = new ObjectMapper();
                String caminhosJson = jsonMapper.writeValueAsString(caminhosArquivos);
                nova.setCaminhoArquivoZip(caminhosJson);
                solicitacaoService.atualizarSolicitacao(nova);
            }
            
            try {
                emailService.enviarEmailComLogo(
                    nova.getEmail(),
                    "Solicitação registrada - Protocolo: " + nova.getProtocolo(),
                    nova
                );
                System.out.println("E-mail enviado com sucesso para: " + nova.getEmail());
            } catch (Exception e) {
                System.err.println("ERRO ao enviar e-mail: " + e.getMessage());
            }
            
            SolicitacaoHistorico historicoCriacao = new SolicitacaoHistorico();
            historicoCriacao.setProtocolo(nova.getProtocolo());
            historicoCriacao.setDataHora(LocalDateTime.now());
            historicoCriacao.setStatus(nova.getStatus());
            historicoCriacao.setObservacao("Solicitação criada com sucesso" + 
                    (arquivos.isEmpty() ? "" : " com " + arquivos.size() + " imagem(ns) anexada(s)"));
            historicoCriacao.setTipo("criacao");
            solicitacaoService.salvarHistorico(historicoCriacao);
            
            return ResponseEntity.ok(nova);
            
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Erro ao processar arquivo: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Erro ao salvar solicitação: " + e.getMessage());
        }
    }
    
    private String obterExtensao(String fileName) {
        if (fileName == null) return ".jpg";
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0) {
            return fileName.substring(lastDot);
        }
        return ".jpg";
    }
    
    // ============================================
    // ENDPOINT PARA CONSULTAR POR CPF
    // ============================================
@GetMapping("/consultar/{cpf}")
@CrossOrigin(origins = {"${client.host}", "${client.host2}", "${client.host3}"})
public ResponseEntity<?> consultarSolicitacoesPorCpf(@PathVariable String cpf) {
    try {
        String cpfLimpo = cpf.replaceAll("[^0-9]", "");
        
        if (cpfLimpo.length() != 11) {
            return ResponseEntity.badRequest().body("CPF inválido - deve conter 11 dígitos");
        }
        
        // Criptografa o CPF recebido para buscar no banco
        String cpfCriptografado = EncryptionUtil.encrypt(cpfLimpo);
        
        List<Solicitacao> solicitacoes = solicitacaoService.buscarPorCpf(cpfCriptografado);
        
        List<Map<String, Object>> resultado = new ArrayList<>();
        for (Solicitacao s : solicitacoes) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", s.getId());
            item.put("protocolo", s.getProtocolo());
            item.put("dataHora", s.getDataHora());
            item.put("tipo", s.getTipo());
            item.put("bairro", s.getBairro());
            item.put("municipio", s.getMunicipio());
            item.put("status", s.getStatus());
            resultado.add(item);
        }
        
        return ResponseEntity.ok(resultado);
        
    } catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.internalServerError().body("Erro ao consultar solicitações: " + e.getMessage());
    }
}

    // ============================================
    // ENDPOINT PARA BUSCAR POR PROTOCOLO
    // ============================================
    @GetMapping("/protocolo/{protocolo}")
    @CrossOrigin(origins = {"${client.host}", "${client.host2}", "${client.host3}"})
    public ResponseEntity<?> consultarPorProtocolo(@PathVariable String protocolo) {
        try {
            Optional<Solicitacao> solicitacao = solicitacaoService.buscarPorProtocolo(protocolo);
            
            if (solicitacao.isPresent()) {
                Map<String, Object> resultado = new HashMap<>();
                Solicitacao s = solicitacao.get();
                resultado.put("id", s.getId());
                resultado.put("protocolo", s.getProtocolo());
                resultado.put("dataHora", s.getDataHora());
                resultado.put("tipo", s.getTipo());
                resultado.put("bairro", s.getBairro());
                resultado.put("municipio", s.getMunicipio());
                resultado.put("status", s.getStatus());
                resultado.put("nome", s.getNome());
                resultado.put("email", s.getEmail());
                resultado.put("telefone", s.getTelefone());
                resultado.put("endereco", s.getEndereco());
                resultado.put("cep", s.getCep());
                resultado.put("comentarioUsuario", s.getComentarioUsuario());
                resultado.put("comentarioResp", s.getComentarioResp());
                resultado.put("caminhoArquivoZip", s.getCaminhoArquivoZip());
                
                return ResponseEntity.ok(resultado);
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Erro ao consultar protocolo: " + e.getMessage());
        }
    }

    // ============================================
    // ENDPOINT PARA HISTÓRICO
    // ============================================
    @GetMapping("/historico/{protocolo}")
    @CrossOrigin(origins = {"${client.host}", "${client.host2}", "${client.host3}"})
    public ResponseEntity<?> consultarHistorico(@PathVariable String protocolo) {
        try {
            List<SolicitacaoHistorico> historico = solicitacaoService.buscarHistoricoPorProtocolo(protocolo);
            
            if (historico.isEmpty()) {
                return ResponseEntity.ok(new ArrayList<>());
            }
            
            List<Map<String, Object>> resultado = new ArrayList<>();
            for (SolicitacaoHistorico h : historico) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", h.getId());
                item.put("protocolo", h.getProtocolo());
                item.put("dataHora", h.getDataHora());
                item.put("status", h.getStatus());
                item.put("observacao", h.getObservacao());
                item.put("tipo", h.getTipo());
                resultado.add(item);
            }
            
            return ResponseEntity.ok(resultado);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Erro ao consultar histórico: " + e.getMessage());
        }
    }

    // ============================================
    // ENDPOINT PARA DOWNLOAD DE ARQUIVOS
    // ============================================
    @GetMapping("/download/{protocolo}")
    @CrossOrigin(origins = {"${client.host}", "${client.host2}", "${client.host3}"})
    public ResponseEntity<?> downloadArquivos(@PathVariable String protocolo) {
        try {
            Optional<Solicitacao> solicitacao = solicitacaoService.buscarPorProtocolo(protocolo);
            
            if (solicitacao.isPresent() && solicitacao.get().getCaminhoArquivoZip() != null) {
                String caminhosJson = solicitacao.get().getCaminhoArquivoZip();
                ObjectMapper mapper = new ObjectMapper();
                List<String> caminhosArquivos = mapper.readValue(caminhosJson, List.class);
                
                if (caminhosArquivos.isEmpty()) {
                    return ResponseEntity.notFound().build();
                }
                
                if (caminhosArquivos.size() == 1) {
                    Path filePath = Paths.get(caminhosArquivos.get(0));
                    byte[] arquivo = Files.readAllBytes(filePath);
                    String nomeArquivo = filePath.getFileName().toString();
                    
                    return ResponseEntity.ok()
                            .header("Content-Disposition", "attachment; filename=\"" + nomeArquivo + "\"")
                            .contentType(MediaType.APPLICATION_OCTET_STREAM)
                            .body(arquivo);
                }
                
                Path filePath = Paths.get(caminhosArquivos.get(0));
                byte[] arquivo = Files.readAllBytes(filePath);
                String nomeArquivo = filePath.getFileName().toString();
                
                return ResponseEntity.ok()
                        .header("Content-Disposition", "attachment; filename=\"" + nomeArquivo + "\"")
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .body(arquivo);
                        
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // ============================================
    // ENDPOINT PARA LISTAR IMAGENS DE UM PROTOCOLO
    // ============================================
    @GetMapping("/imagens/{protocolo}")
    @CrossOrigin(origins = {"${client.host}", "${client.host2}", "${client.host3}"})
    public ResponseEntity<?> listarImagens(@PathVariable String protocolo) {
        try {
            System.out.println("=== LISTAR IMAGENS ===");
            System.out.println("Protocolo: " + protocolo);
            
            Optional<Solicitacao> solicitacao = solicitacaoService.buscarPorProtocolo(protocolo);
            
            if (!solicitacao.isPresent()) {
                System.out.println("Solicitação não encontrada");
                return ResponseEntity.ok(new ArrayList<>());
            }
            
            String caminhosJson = solicitacao.get().getCaminhoArquivoZip();
            System.out.println("Caminhos JSON: " + caminhosJson);
            
            if (caminhosJson == null || caminhosJson.isEmpty()) {
                System.out.println("Nenhuma imagem encontrada");
                return ResponseEntity.ok(new ArrayList<>());
            }
            
            ObjectMapper mapper = new ObjectMapper();
            List<String> caminhosArquivos = mapper.readValue(caminhosJson, List.class);
            
            System.out.println("Arquivos encontrados: " + caminhosArquivos.size());
            
            List<Map<String, Object>> imagens = new ArrayList<>();
            for (int i = 0; i < caminhosArquivos.size(); i++) {
                String caminho = caminhosArquivos.get(i);
                Path filePath = Paths.get(caminho);
                String nomeArquivo = filePath.getFileName().toString();
                
                Map<String, Object> imagemInfo = new HashMap<>();
                imagemInfo.put("id", i);
                imagemInfo.put("url", "/home/solicitacoes/imagem/" + protocolo + "/" + i);
                imagemInfo.put("nome", nomeArquivo);
                imagemInfo.put("indice", i);
                
                if (Files.exists(filePath)) {
                    imagemInfo.put("tamanho", Files.size(filePath));
                    imagemInfo.put("existe", true);
                } else {
                    imagemInfo.put("existe", false);
                    System.out.println("Arquivo não encontrado: " + caminho);
                }
                
                imagens.add(imagemInfo);
            }
            
            System.out.println("Retornando " + imagens.size() + " imagens");
            return ResponseEntity.ok(imagens);
            
        } catch (Exception e) {
            System.err.println("Erro ao listar imagens: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(new ArrayList<>());
        }
    }
    
    // ============================================
    // ENDPOINT PARA SERVIR UMA IMAGEM ESPECÍFICA
    // ============================================
    @GetMapping("/imagem/{protocolo}/{indice}")
    @CrossOrigin(origins = {"${client.host}", "${client.host2}", "${client.host3}"})
    public ResponseEntity<?> servirImagem(@PathVariable String protocolo, @PathVariable int indice) {
        try {
            System.out.println("=== SERVIR IMAGEM ===");
            System.out.println("Protocolo: " + protocolo + ", Índice: " + indice);
            
            Optional<Solicitacao> solicitacao = solicitacaoService.buscarPorProtocolo(protocolo);
            
            if (!solicitacao.isPresent()) {
                System.out.println("Solicitação não encontrada");
                return ResponseEntity.notFound().build();
            }
            
            String caminhosJson = solicitacao.get().getCaminhoArquivoZip();
            if (caminhosJson == null || caminhosJson.isEmpty()) {
                System.out.println("Nenhum arquivo encontrado");
                return ResponseEntity.notFound().build();
            }
            
            ObjectMapper mapper = new ObjectMapper();
            List<String> caminhosArquivos = mapper.readValue(caminhosJson, List.class);
            
            if (indice < 0 || indice >= caminhosArquivos.size()) {
                System.out.println("Índice inválido: " + indice);
                return ResponseEntity.notFound().build();
            }
            
            Path filePath = Paths.get(caminhosArquivos.get(indice));
            
            if (!Files.exists(filePath)) {
                System.out.println("Arquivo não existe: " + filePath);
                return ResponseEntity.notFound().build();
            }
            
            byte[] imagem = Files.readAllBytes(filePath);
            String contentType = Files.probeContentType(filePath);
            
            if (contentType == null) {
                String fileName = filePath.getFileName().toString().toLowerCase();
                if (fileName.endsWith(".png")) {
                    contentType = "image/png";
                } else if (fileName.endsWith(".heic") || fileName.endsWith(".heif")) {
                    contentType = "image/heic";
                } else {
                    contentType = "image/jpeg";
                }
            }
            
            System.out.println("Servindo imagem: " + filePath.getFileName() + " (" + contentType + ")");
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(imagem);
            
        } catch (Exception e) {
            System.err.println("Erro ao servir imagem: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ============================================
    // ENDPOINTS PARA ADMIN
    // ============================================
    
@GetMapping("/admin/solicitacoes/todas")
@CrossOrigin(origins = {"${client.host}", "${client.host2}", "${client.host3}"}, allowCredentials = "true")
public ResponseEntity<List<Map<String, Object>>> listarTodasSolicitacoes() {
    List<Solicitacao> solicitacoes = solicitacaoService.listarTodas();
    
    List<Map<String, Object>> resultado = new ArrayList<>();
    for (Solicitacao s : solicitacoes) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", s.getId());
        item.put("protocolo", s.getProtocolo());
        item.put("dataHora", s.getDataHora());
        item.put("tipo", s.getTipo());
        item.put("bairro", s.getBairro());
        item.put("municipio", s.getMunicipio());
        item.put("status", s.getStatus());
        item.put("nome", s.getNome());
        item.put("email", s.getEmail());
        item.put("telefone", s.getTelefone());
        item.put("endereco", s.getEndereco());
        item.put("cep", s.getCep());
        item.put("comentarioUsuario", s.getComentarioUsuario());
        item.put("comentarioResp", s.getComentarioResp());
        item.put("cpf", s.getCpfDecrypted()); // CPF DESCRIPTOGRAFADO
        resultado.add(item);
    }
    
    return ResponseEntity.ok(resultado);
}


    @PutMapping("/admin/solicitacoes/atualizar")
    @CrossOrigin(origins = {"${client.host}", "${client.host2}", "${client.host3}"}, allowCredentials = "true")
    public ResponseEntity<Solicitacao> atualizarSolicitacaoAdmin(@RequestBody AtualizarSolicitacaoRequest request) {
        Solicitacao atualizada = solicitacaoService.atualizarStatusComentario(
            request.getId(),
            request.getProtocolo(),
            request.getStatus(),
            request.getComentarioResp()
        );
        
        Optional<Solicitacao> optional = solicitacaoService.buscarPorId(request.getId());
        if (optional.isPresent()) {
            Solicitacao antiga = optional.get();
            boolean statusMudou = !antiga.getStatus().equals(request.getStatus());
            boolean comentarioMudou = (request.getComentarioResp() != null && 
                                      !request.getComentarioResp().equals(antiga.getComentarioResp()));
            
            if ((statusMudou || comentarioMudou) && antiga.getEmail() != null) {
                try {
                    emailService.enviarEmailAtualizacaoStatus(
                        antiga.getEmail(),
                        antiga.getNome(),
                        antiga.getProtocolo(),
                        statusMudou ? antiga.getStatus() : null,
                        request.getStatus(),
                        comentarioMudou ? request.getComentarioResp() : null,
                        antiga.getTipo()
                    );
                } catch (Exception e) {
                    System.err.println("ERRO ao enviar e-mail: " + e.getMessage());
                }
            }
        }
        
        return ResponseEntity.ok(atualizada);
    }

    // ============================================
    // ENDPOINT PRINCIPAL PARA ATUALIZAR STATUS
    // ============================================
    @PutMapping("/atualizar")
    @CrossOrigin(origins = {"${client.host}", "${client.host2}", "${client.host3}"}, allowCredentials = "true")
    public ResponseEntity<Map<String, Object>> atualizarSolicitacao(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            System.out.println("=== RECEBEU REQUISIÇÃO PUT /atualizar ===");
            
            Long id = Long.valueOf(payload.get("id").toString());
            String protocolo = payload.get("protocolo").toString();
            String status = payload.get("status").toString();
            String comentarioResp = payload.get("comentarioResp") != null ? 
                                    payload.get("comentarioResp").toString() : "";
            
            Optional<Solicitacao> optional = solicitacaoRepository.findById(id);
            if (!optional.isPresent()) {
                response.put("success", false);
                response.put("error", "Solicitação não encontrada");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            Solicitacao solicitacao = optional.get();
            String statusAntigo = solicitacao.getStatus();
            String comentarioAntigo = solicitacao.getComentarioResp();
            
            boolean statusMudou = !status.equals(statusAntigo);
            boolean comentarioMudou = comentarioResp != null && 
                                      (comentarioAntigo == null || !comentarioResp.equals(comentarioAntigo));
            
            solicitacao.setStatus(status);
            solicitacao.setComentarioResp(comentarioResp);
            Solicitacao saved = solicitacaoRepository.save(solicitacao);
            
            SolicitacaoHistorico historico = new SolicitacaoHistorico();
            historico.setProtocolo(solicitacao.getProtocolo());
            historico.setDataHora(LocalDateTime.now());
            historico.setStatus(status);
            
            String observacaoHistorico = "";
            if (statusMudou && comentarioMudou) {
                observacaoHistorico = "Status alterado de '" + statusAntigo + "' para '" + status + 
                                     "' e resposta atualizada: " + comentarioResp;
            } else if (statusMudou) {
                observacaoHistorico = "Status alterado de '" + statusAntigo + "' para '" + status + "'";
            } else if (comentarioMudou) {
                observacaoHistorico = "Resposta da prefeitura atualizada: " + comentarioResp;
            } else {
                observacaoHistorico = "Solicitação atualizada";
            }
            
            historico.setObservacao(observacaoHistorico);
            historico.setTipo("atualizacao");
            solicitacaoService.salvarHistorico(historico);
            
            if (statusMudou || comentarioMudou) {
                try {
                    String emailDestinatario = solicitacao.getEmail();
                    if (emailDestinatario != null && !emailDestinatario.isEmpty()) {
                        emailService.enviarEmailAtualizacaoStatus(
                            emailDestinatario,
                            solicitacao.getNome(),
                            solicitacao.getProtocolo(),
                            statusMudou ? statusAntigo : null,
                            status,
                            comentarioMudou ? comentarioResp : null,
                            solicitacao.getTipo()
                        );
                        System.out.println("✅ E-mail de atualização enviado");
                    }
                } catch (Exception e) {
                    System.err.println("❌ ERRO ao enviar e-mail: " + e.getMessage());
                }
            }
            
            response.put("success", true);
            response.put("message", "Solicitação atualizada com sucesso");
            response.put("id", saved.getId());
            response.put("protocolo", saved.getProtocolo());
            response.put("status", saved.getStatus());
            response.put("comentarioResp", saved.getComentarioResp());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ ERRO ao atualizar: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Erro ao atualizar: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}