package com.olivia.demotest2.ai.chat.config;

import com.volcengine.ark.runtime.service.ArkService;
import com.zhipu.oapi.ClientV4;
import lombok.Data;
import okhttp3.ConnectionPool;
import okhttp3.Dispatcher;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
@ConfigurationProperties(prefix = "ai")
@Data
public class AiConfig {

    private String apiKey="26a9d4309544c2c84f9fe38f36437581.EscstRG1IRNlqHn5";

    private String apiKeyDB="54b41b5f-9bdf-43ed-be85-f681126f9b36";

    @Bean
    public ClientV4 getClientV4() {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalArgumentException("API key must not be empty");
        }
        return new ClientV4.Builder(apiKey).build();
    }

    @Bean
    public ArkService getArkService(){
        ConnectionPool connectionPool= new ConnectionPool(5,1, TimeUnit.SECONDS);
        Dispatcher dispatcher = new Dispatcher();
        ArkService service=ArkService.builder()
                .apiKey(apiKeyDB)
                .dispatcher(dispatcher)
                .connectionPool(connectionPool)
                .timeout(Duration.ofSeconds(120))
                .connectTimeout(Duration.ofSeconds(20))
                .retryTimes(2)
                .build();
        return service;
    }
}