package com.wcw.xinyumall.conf;

import com.wcw.xinyumall.properties.AgentProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
public class AgentWebClientConfig {

    private final AgentProperties agentProperties;

    @Bean
    public WebClient agentWebClient() {
        return WebClient.builder()
                .baseUrl(agentProperties.getBaseUrl())
                .build();
    }
}