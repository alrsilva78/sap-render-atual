
package com.sap.sap.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SendGridEmailService {

    private static final Logger logger =
            LoggerFactory.getLogger(SendGridEmailService.class);

    @Value("${brevo.api.key:}")
    private String apiKey;

    @Value("${email.from}")
    private String emailFrom;

    @Value("${email.from.name:Portal do Cidadão}")
    private String emailFromName;

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://api.brevo.com/v3")
            .build();

    // Envio de email em texto
    public void enviarEmailTexto(
            String destinatario,
            String assunto,
            String corpo) {

        String html = corpo.replace("\n", "<br/>");

        enviarEmailHtml(destinatario, assunto, html);
    }

    // Envio de email HTML
    public void enviarEmailHtml(
            String destinatario,
            String assunto,
            String htmlContent) {

        if (apiKey == null || apiKey.isBlank()) {
            logger.error("Chave API do Brevo não configurada!");
            return;
        }

        try {

            Map<String, Object> sender = new HashMap<>();
            sender.put("name", emailFromName);
            sender.put("email", emailFrom);

            Map<String, Object> recipient = new HashMap<>();
            recipient.put("email", destinatario);

            Map<String, Object> payload = new HashMap<>();
            payload.put("sender", sender);
            payload.put("to", List.of(recipient));
            payload.put("subject", assunto);
            payload.put("htmlContent", htmlContent);

            // Enviar email pelo Brevo sem anexar a logo.
            // A logo é carregada diretamente pelo HTML
            // através de um endereço HTTPS público.

            Map<?, ?> response = restClient.post()
                    .uri("/smtp/email")
                    .header("api-key", apiKey)
                    .header("accept", "application/json")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(Map.class);

            logger.info(
                    "Email enviado pelo Brevo para: {}. Resposta: {}",
                    destinatario,
                    response
            );

        } catch (RestClientResponseException e) {

            logger.error(
                    "Erro na API Brevo. HTTP {}: {}",
                    e.getStatusCode(),
                    e.getResponseBodyAsString()
            );

        } catch (Exception e) {

            logger.error(
                    "Erro ao enviar email pelo Brevo: {}",
                    e.getMessage(),
                    e
            );
        }
    }
}
