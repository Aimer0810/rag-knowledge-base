package com.rag.server.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("RAG 智能知识库系统 API")
                .version("1.0.0")
                .description("基于 Dify 的 RAG 智能知识库问答系统"));
    }
}
