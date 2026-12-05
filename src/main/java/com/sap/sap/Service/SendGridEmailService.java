package com.sap.sap.Service;

import com.sendgrid.*;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Attachments;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.util.Base64;

@Service
public class SendGridEmailService {

    private static final Logger logger = LoggerFactory.getLogger(SendGridEmailService.class);

    @Value("${sendgrid.api.key:}")
    private String apiKey;

    @Value("${email.from:nao-responder@seudominio.com}")
    private String emailFrom;

    // Método para enviar email TEXTO
    public void enviarEmailTexto(String destinatario, String assunto, String corpo) {
        enviarEmailHtml(destinatario, assunto, corpo.replace("\n", "<br/>"));
    }

    // Método para enviar email HTML com LOGO
    public void enviarEmailHtml(String destinatario, String assunto, String htmlContent) {
        if (apiKey == null || apiKey.isEmpty()) {
            logger.error("❌ SendGrid API Key não configurada!");
            return;
        }

        try {
            Email from = new Email(emailFrom, "Portal do Cidadão");
            Email to = new Email(destinatario);
            Content content = new Content("text/html", htmlContent);
            Mail mail = new Mail(from, assunto, to, content);

            // Carregar a logo da pasta resources
            try {
                ClassPathResource logoResource = new ClassPathResource("static/img/logo.png");
                
                if (logoResource.exists()) {
                    byte[] logoBytes = logoResource.getContentAsByteArray();
                    String logoBase64 = Base64.getEncoder().encodeToString(logoBytes);
                    
                    Attachments attachments = new Attachments();
                    attachments.setContent(logoBase64);
                    attachments.setType("image/png");
                    attachments.setFilename("logo.png");
                    attachments.setDisposition("inline");
                    attachments.setContentId("logoImage");
                    mail.addAttachments(attachments);
                    
                    logger.info("✅ Logo anexada com sucesso! Tamanho: {} bytes", logoBytes.length);
                } else {
                    logger.warn("⚠️ Arquivo logo.png não encontrado em static/img/");
                }
            } catch (Exception e) {
                logger.warn("⚠️ Não foi possível anexar a logo: {}", e.getMessage());
            }

            SendGrid sg = new SendGrid(apiKey);
            Request request = new Request();
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());

            Response response = sg.api(request);
            
            if (response.getStatusCode() >= 200 && response.getStatusCode() < 300) {
                logger.info("✅ E-mail enviado com sucesso para: {}", destinatario);
            } else {
                logger.error("❌ Erro ao enviar e-mail. Status: {}, Body: {}", 
                    response.getStatusCode(), response.getBody());
            }
        } catch (Exception e) {
            logger.error("❌ Erro ao enviar e-mail: {}", e.getMessage());
        }
    }
}