package com.sap.sap.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        
        // 🔥 NOVO: Servir arquivos estáticos do React (pasta static)
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(3600);
        
        // Servir arquivos da pasta uploads
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/")
                .setCachePeriod(3600);
                
        // Servir imagens das solicitações
        registry.addResourceHandler("/home/solicitacoes/imagens/**")
                .addResourceLocations("file:uploads/")
                .setCachePeriod(3600);
    }
}