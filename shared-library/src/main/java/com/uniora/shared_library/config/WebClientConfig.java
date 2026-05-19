package com.uniora.shared_library.config;

import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import io.netty.resolver.DefaultAddressResolverGroup;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient.Builder getClientConfig() {
        final int size = 16 * 1024 * 1024;
        final ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(size))
                .build();
        return WebClient.builder().exchangeStrategies(strategies);
    }

    @Bean
    public WebClient getClientConfigWithHttps() {
        return WebClient.builder().clientConnector(new ReactorClientHttpConnector(getSSLHttpClient())).build();
    }

    @SneakyThrows
    private HttpClient getSSLHttpClient() {
        var sslContext = SslContextBuilder.
                forClient()
                .trustManager(InsecureTrustManagerFactory.INSTANCE)
                .build();
        return HttpClient
                .create()
                .resolver(DefaultAddressResolverGroup.INSTANCE)
                .secure(t -> t.sslContext(sslContext));
    }
}