package com.sap.sap.Service;

import com.sap.sap.Entity.Solicitacao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private SendGridEmailService sendGridEmailService;

    @Value("${client.host:https://sap-app-2r31.onrender.com}")
    private String frontendUrl;

    // Método para enviar email texto (recuperação de senha)
    public void enviarEmailTexto(String destinatario, String assunto, String corpo) {
        logger.info("Enviando email texto para: {}", destinatario);
        sendGridEmailService.enviarEmailTexto(destinatario, assunto, corpo);
    }

    // Método para recuperação de senha
    public void enviarEmailRecuperacaoSenha(String destinatario, String token, String nome) {
        logger.info("Preparando email de recuperação para: {}", destinatario);
        
        String linkRecuperacao = frontendUrl + "/resetar-senha?token=" + token;
        
        String corpoEmail = String.format(
            "Olá %s,\n\n" +
            "Recebemos uma solicitação para redefinir a senha da sua conta administrativa.\n\n" +
            "Clique no link abaixo para criar uma nova senha:\n" +
            "%s\n\n" +
            "Este link é válido por 1 hora.\n\n" +
            "Se você não solicitou esta alteração, ignore este e-mail.\n\n" +
            "Atenciosamente,\n" +
            "Equipe SAP - Portal do Cidadão",
            nome,
            linkRecuperacao
        );
        
        enviarEmailTexto(destinatario, "Recuperação de Senha - SAP", corpoEmail);
    }

    // ✅ MÉTODO PARA ENVIAR EMAIL COM LOGO (HTML)
    public void enviarEmailComLogo(String destinatario, String assunto, Solicitacao s) {
        logger.info("Enviando email com HTML e logo para: {}", destinatario);
        
        // Definir email do responsável baseado no tipo
        String emailResponsavel = "";
        String tipoCompleto = s.getTipo().toLowerCase();
        
        if (tipoCompleto.contains("iluminação") || tipoCompleto.contains("iluminacao")) {
            emailResponsavel = "teste.iluminacao@com";
        } else if (tipoCompleto.contains("asfalto")) {
            emailResponsavel = "teste.asfalto@com";
        } else if (tipoCompleto.contains("tapa buraco") || tipoCompleto.contains("tapa-buraco")) {
            emailResponsavel = "teste.tapaburaco@com";
        } else if (tipoCompleto.contains("coleta") && tipoCompleto.contains("lixo")) {
            emailResponsavel = "teste.coletalixo@com";
        } else if (tipoCompleto.contains("saneamento")) {
            emailResponsavel = "teste.saneamento@com";
        } else if (tipoCompleto.contains("poda")) {
            emailResponsavel = "teste.poda@com";
        } else {
            emailResponsavel = "teste.geral@com";
        }
        
        // Comentário do usuário (se houver)
        String comentarioHtml = "";
        if (s.getComentarioUsuario() != null && !s.getComentarioUsuario().trim().isEmpty()) {
            comentarioHtml = """
                <hr/>
                <p><strong>📝 Comentário do solicitante:</strong></p>
                <p style="background:#f8f9fa; padding:10px; border-radius:5px;">
                    %s
                </p>
            """.formatted(s.getComentarioUsuario());
        }
        
        // HTML do email com LOGO (usando cid:logoImage)
        String html = """
            <html>
                <body style="font-family: Arial, sans-serif; margin:0; padding:0; background:#f4f6f9;">
                    <div style="max-width:600px; margin:20px auto; background:white; padding:25px; border-radius:10px;">
                        
                        <!-- LOGO (usando imagem inline do anexo) -->
                        <div style="text-align:center; margin-bottom:20px;">
                            <img src="https://sap-wtyb.onrender.com/img/logo.png"
                                alt="Portal do Cidadão"
                                width="120"
                                style="display:block; width:120px; height:auto; border:0;"/>
                            <h3 style="color:#0066CC; margin-top:10px;">Portal do Cidadão</h3>
                        </div>

                        <h2 style="color:#28a745; text-align:center;">
                            ✅ Solicitação registrada com sucesso
                        </h2>

                        <hr/>

                        <p><strong>📋 Protocolo:</strong> %s</p>
                        <p><strong>📊 Status:</strong> %s</p>
                        <p><strong>🏷️ Tipo:</strong> %s</p>

                        <hr/>

                        <p><strong>👤 Nome:</strong> %s</p>
                        <p><strong>📧 E-mail:</strong> %s</p>
                        <p><strong>📞 Telefone:</strong> %s</p>
                        <p><strong>📍 Endereço:</strong> %s</p>
                        <p><strong>🏘️ Bairro:</strong> %s</p>
                        <p><strong>🌆 Município:</strong> %s</p>

                        %s

                        <hr/>

                        <div style="text-align:center; margin-top:20px;">
                            <a href="%s/consultar" style="background:#0066CC; color:white; padding:10px 20px; text-decoration:none; border-radius:5px;">
                                Acompanhar minha solicitação
                            </a>
                        </div>

                        <hr/>
                        <div style="text-align:center; font-size:12px; color:#888;">
                            E-mail automático - não responda<br/>
                            Portal do Cidadão - Prefeitura Municipal
                        </div>
                    </div>
                </body>
            </html>
            """.formatted(
                s.getProtocolo(),
                s.getStatus(),
                s.getTipo(),
                s.getNome(),
                s.getEmail(),
                s.getTelefone() != null ? s.getTelefone() : "não informado",
                s.getEndereco(),
                s.getBairro(),
                s.getMunicipio(),
                comentarioHtml,
                frontendUrl
            );
        
        // Enviar para o solicitante
        sendGridEmailService.enviarEmailHtml(destinatario, assunto + " - " + s.getTipo(), html);
        
        // Enviar também para o responsável
        sendGridEmailService.enviarEmailHtml(emailResponsavel, assunto + " - " + s.getTipo(), html);
        
        logger.info("✅ E-mail HTML enviado para solicitante: {} e responsável: {}", destinatario, emailResponsavel);
    }

    // ✅ MÉTODO PARA ENVIAR ATUALIZAÇÃO DE STATUS (HTML)
    public void enviarEmailAtualizacaoStatus(
            String destinatario,
            String nome,
            String protocolo,
            String statusAntigo,
            String statusNovo,
            String comentarioResp,
            String tipo) {
        
        logger.info("Enviando atualização de status HTML para: {}", destinatario);
        
        String statusIcon = switch (statusNovo.toLowerCase()) {
            case "aberto" -> "🟠";
            case "em análise", "em andamento" -> "🔵";
            case "atendida", "concluído" -> "✅";
            case "cancelado" -> "❌";
            default -> "📋";
        };
        
        String statusColor = switch (statusNovo.toLowerCase()) {
            case "aberto" -> "#ff9800";
            case "em análise", "em andamento" -> "#2196f3";
            case "atendida", "concluído" -> "#28a745";
            case "cancelado" -> "#dc3545";
            default -> "#666";
        };
        
        String comentarioHtml = "";
        if (comentarioResp != null && !comentarioResp.isEmpty()) {
            comentarioHtml = """
                <div style="background:#e8f5e9; padding:15px; border-radius:8px; margin:15px 0; border-left:4px solid #28a745;">
                    <p style="margin:0;"><strong>💬 Resposta da Prefeitura:</strong></p>
                    <p style="margin:5px 0 0 0;">%s</p>
                </div>
            """.formatted(comentarioResp);
        }
        
        String html = """
            <html>
                <body style="font-family: Arial, sans-serif; margin:0; padding:0; background:#f4f6f9;">
                    <div style="max-width:600px; margin:20px auto; background:white; padding:25px; border-radius:10px;">
                        
                        <div style="text-align:center; margin-bottom:20px;">
                            <img src="https://sap-wtyb.onrender.com/img/logo.png"
                                alt="Portal do Cidadão"
                                width="120"
                                style="display:block; width:120px; height:auto; border:0;"/>
                            <h3 style="color:#0066CC; margin-top:10px;">Portal do Cidadão</h3>
                        </div>
                        
                        <h2 style="color:%s; text-align:center;">
                            %s Atualização da sua solicitação
                        </h2>
                        
                        <hr/>
                        
                        <p><strong>Olá %s,</strong></p>
                        
                        <p>Sua solicitação foi atualizada pela prefeitura.</p>
                        
                        <div style="background:#f8f9fa; padding:15px; border-radius:8px; margin:15px 0;">
                            <p><strong>📋 Protocolo:</strong> %s</p>
                            <p><strong>🏷️ Tipo:</strong> %s</p>
                            <p><strong>📊 Status anterior:</strong> %s</p>
                            <p><strong>📊 Novo status:</strong> 
                                <span style="color:%s; font-weight:bold;">
                                    %s %s
                                </span>
                            </p>
                        </div>
                        
                        %s
                        
                        <hr/>
                        
                        <div style="text-align:center; margin-top:20px;">
                            <a href="%s/consultar" style="background:#0066CC; color:white; padding:10px 20px; text-decoration:none; border-radius:5px;">
                                Acompanhar minha solicitação
                            </a>
                        </div>
                        
                        <hr/>
                        <div style="text-align:center; font-size:12px; color:#888;">
                            E-mail automático - não responda<br/>
                            Portal do Cidadão - Prefeitura Municipal
                        </div>
                    </div>
                </body>
            </html>
            """.formatted(
                statusColor,
                statusIcon,
                nome,
                protocolo,
                tipo,
                statusAntigo != null ? statusAntigo : "Não informado",
                statusColor,
                statusIcon,
                statusNovo,
                comentarioHtml,
                frontendUrl
            );
        
        sendGridEmailService.enviarEmailHtml(destinatario, "Atualização da Solicitação - Protocolo: " + protocolo, html);
        
        logger.info("✅ E-mail de atualização HTML enviado para: {}", destinatario);
    }
}