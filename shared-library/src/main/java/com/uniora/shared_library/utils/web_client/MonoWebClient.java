package com.uniora.shared_library.utils.web_client;

import com.uniora.shared_library.config.WebClientConfig;
import com.uniora.shared_library.utils.common.AppUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class MonoWebClient {

    private final WebClientConfig webClientConfig;
    
    public <T, K> Mono<T> doPostWithPostBodyAndHeaders(Class<T> dataOut, K data, String uri, LinkedMultiValueMap<String, String> header) {
        log.info("Data {}", data);
        return webClientConfig.getClientConfig().build()
                .post()
                .uri(uri)
                .bodyValue(data)
                .headers(AppUtil.consumeHeaders(header))
                .retrieve().bodyToMono(dataOut);
    }

    public <T, K> Mono<T> doPostWithPostBodyHeadersAndTypeReference(ParameterizedTypeReference<T> dataOut, K data, String uri, LinkedMultiValueMap<String, String> header) {
        log.info("Data {}", data);
        return webClientConfig.getClientConfig().build()
                .post()
                .uri(uri)
                .bodyValue(data)
                .headers(AppUtil.consumeHeaders(header))
                .retrieve().bodyToMono(dataOut);
    }

    public <T> Mono<T> doPostWithoutBody(ParameterizedTypeReference<T> dataOut, String uri, LinkedMultiValueMap<String, String> header) {
        return webClientConfig.getClientConfig().build()
                .post()
                .uri(uri)
                .headers(AppUtil.consumeHeaders(header))
                .retrieve()
                .bodyToMono(dataOut);
    }


    public <T, K> Mono<T> doPostWithPostBody(Class<T> dataOut, K data, String uri) {
        log.info("Data {}", data);
        return webClientConfig.getClientConfig().build()
                .post()
                .uri(uri)
                .bodyValue(data)
                .retrieve().bodyToMono(dataOut);
    }

    public <T, K> Mono<T> doPutWithPostBodyAndHeaders(Class<T> dataOut, K data, String uri, LinkedMultiValueMap<String, String> header) {
        log.info("Data {}", data);
        return webClientConfig.getClientConfig()
                .build()
                .put()
                .uri(uri)
                .bodyValue(data)
                .headers(AppUtil.consumeHeaders(header))
                .retrieve().bodyToMono(dataOut);
    }

    public <T> Mono<T> doGetWithHeaders(Class<T> dataOut, String uri, LinkedMultiValueMap<String, String> header) {
        return webClientConfig.getClientConfig()
                .build()
                .get()
                .uri(uri)
                .headers(AppUtil.consumeHeaders(header))
                .retrieve().bodyToMono(dataOut);
    }

    public <T> Mono<T> doGetWithHeadersAndTypeReference(ParameterizedTypeReference<T> dataOut, String uri, LinkedMultiValueMap<String, String> header) {
        return webClientConfig.getClientConfig()
                .build()
                .get()
                .uri(uri)
                .headers(AppUtil.consumeHeaders(header))
                .retrieve().bodyToMono(dataOut);
    }

    public <T> Mono<T> doGet(Class<T> dataOut, String uri) {
        return webClientConfig.getClientConfig()
                .build()
                .get()
                .uri(uri)
                .retrieve().bodyToMono(dataOut);
    }

    public <T> Mono<T> doGet(ParameterizedTypeReference<T> dataOut, String uri) {
        return webClientConfig.getClientConfig()
                .build()
                .get()
                .uri(uri)
                .retrieve().bodyToMono(dataOut);
    }

    public <T> Mono<T> doGetWithHeaders(ParameterizedTypeReference<T> dataOut, String uri, LinkedMultiValueMap<String, String> header) {
        return this.webClientConfig.getClientConfig()
                .build()
                .get()
                .uri(uri)
                .headers(AppUtil.consumeHeaders(header))
                .retrieve()
                .bodyToMono(dataOut);
    }

    public <T> Mono<T> doPostWithBodyAndHeaders(ParameterizedTypeReference<T> dataOut, MultiValueMap<String, Object> data, String uri, LinkedMultiValueMap<String, String> header) {
        log.info("Data {}", data);
        return webClientConfig.getClientConfig().build()
                .post()
                .uri(uri)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .headers(httpHeaders -> httpHeaders.addAll(header))
                .body(BodyInserters.fromMultipartData(data))
                .retrieve()
                .bodyToMono(dataOut);
    }

    public <T, K> Mono<T> doPutWithBodyAndHeaders(Class<T> dataOut, K data, String uri, LinkedMultiValueMap<String, String> header) {
        log.info("Data {}", data);
        return webClientConfig.getClientConfig().build()
                .put()
                .uri(uri)
                .bodyValue(data)
                .headers(AppUtil.consumeHeaders(header))
                .retrieve().bodyToMono(dataOut);
    }

    public <T, K> Mono<T> doPutWithBodyHeadersAndTypeReference(ParameterizedTypeReference<T> dataOut, K data, String uri, LinkedMultiValueMap<String, String> header) {
        log.info("Data {}", data);
        return webClientConfig.getClientConfig().build()
                .put()
                .uri(uri)
                .bodyValue(data)
                .headers(AppUtil.consumeHeaders(header))
                .retrieve().bodyToMono(dataOut);
    }
}

