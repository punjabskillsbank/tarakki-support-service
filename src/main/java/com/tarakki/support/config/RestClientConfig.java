package com.tarakki.support.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class RestClientConfig {

    public static final String INTERNAL_SERVICE_HEADER = "X-Internal-Service";
    public static final String SUPPORT_SERVICE_ID = "support-service";

    @Value("${restclient.connect-timeout-ms}")
    private int connectTimeout;

    @Value("${restclient.read-timeout-ms}")
    private int readTimeout;

    @Bean
    public RestClient.Builder restClientBuilder() {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofMillis(connectTimeout));
        factory.setReadTimeout(Duration.ofMillis(readTimeout));

        return RestClient.builder()
                .requestFactory(factory);
    }

    @Bean
    public RestClient memberServiceRestClient(
            RestClient.Builder builder,
            @Value("${member.api.endpoint}") String memberApiEndpoint) {

        return builder
                .baseUrl(memberApiEndpoint)
                .defaultHeader(INTERNAL_SERVICE_HEADER, SUPPORT_SERVICE_ID)
                .build();
    }
}