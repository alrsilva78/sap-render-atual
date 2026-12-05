// src/main/java/com/sap/sap/Service/ViaCepService.java
package com.sap.sap.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Service
public class ViaCepService {

    private final RestTemplate restTemplate;
    private final ObjectMapper mapper = new ObjectMapper();
    
    // Cache opcional para melhor performance
    private final Map<String, String> cacheCep = new ConcurrentHashMap<>();

    public ViaCepService() {
        // Configurar timeouts usando SimpleClientHttpRequestFactory
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000); // 5 segundos (em milissegundos)
        factory.setReadTimeout(5000);    // 5 segundos (em milissegundos)
        
        this.restTemplate = new RestTemplate(factory);
    }

    /**
     * Busca os dados do endereço na API ViaCEP (Correios).
     * @param cep CEP no formato sem máscara (ex: 26176200)
     * @return Nome do bairro ou null se não encontrado
     */
    public String buscarBairroPorCep(String cep) {
        // Remove formatação do CEP
        String cepLimpo = cep.replaceAll("[^0-9]", "");
        
        // Verifica cache primeiro
        if (cacheCep.containsKey(cepLimpo)) {
            System.out.println("[ViaCEP] Cache acionado para CEP: " + cepLimpo);
            return cacheCep.get(cepLimpo);
        }
        
        try {
            String url = "https://viacep.com.br/ws/" + cepLimpo + "/json/";
            String respostaJson = restTemplate.getForObject(url, String.class);
            JsonNode root = mapper.readTree(respostaJson);

            // Verifica se o CEP é válido
            if (root.has("erro") && root.get("erro").asBoolean()) {
                System.out.println("[ViaCEP] CEP inválido: " + cep);
                return null;
            }

            // Extrai o bairro da resposta
            JsonNode bairroNode = root.get("bairro");
            String bairro = bairroNode != null ? bairroNode.asText() : null;

            if (bairro != null && !bairro.isEmpty()) {
                System.out.println("[ViaCEP] CEP " + cep + " -> Bairro: " + bairro);
                // Armazena em cache
                cacheCep.put(cepLimpo, bairro);
                return bairro;
            }

        } catch (Exception e) {
            System.err.println("[ViaCEP] Erro ao consultar CEP " + cep + ": " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Limpa o cache (útil para testes ou recarga)
     */
    public void limparCache() {
        cacheCep.clear();
        System.out.println("[ViaCEP] Cache limpo");
    }
}