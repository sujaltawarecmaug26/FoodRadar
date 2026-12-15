package com.cdac.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {
    @Bean
    RestClient googlePlacesRestClient(@Value("${google.places.base-url}") String baseUrl) {
        return client(baseUrl);
    }

    @Bean
    RestClient geocodingRestClient(@Value("${google.geocoding.base-url}") String baseUrl) {
        return client(baseUrl);
    }

    private RestClient client(String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(12000);
        return RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }
}
