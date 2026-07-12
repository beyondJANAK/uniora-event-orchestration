package com.uniora.shared_library.utils.common;

import org.springframework.http.HttpHeaders;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.function.Consumer;

public class AppUtil {
    public static String getURI(String baseUrl, Map<String, String> queryParams, String... args) {
        for (String arg : args) {
            baseUrl = baseUrl.concat(arg);
        }
        if (queryParams != null && !queryParams.isEmpty()) {
            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl);
            queryParams.forEach(builder::queryParam);
            baseUrl = builder.toUriString();
        }
        return baseUrl;
    }

    public static LinkedMultiValueMap<String, String> getHeaders(String authToken,String contentType,String urn) {
        LinkedMultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
        headers.add("Content-Type", contentType);
        if(authToken != null) {
            headers.add("Authorization", "Bearer " +authToken);
            headers.add("URN", urn);
            headers.add("deviceId", "WEB_INTERNAL_SERVICE");
        }
        return headers;
    }

    public static Consumer<HttpHeaders> consumeHeaders(LinkedMultiValueMap<String, String> headers) {
        return httpHeaders -> {
            if (headers != null && !headers.isEmpty()) {
                headers.forEach((key, values) -> values.forEach(value -> httpHeaders.add(key, value)));
            }
        };
    }

    public static String getMethodName() {
        return StackWalker.getInstance()
                .walk(frames -> frames.skip(1).findFirst())
                .map(StackWalker.StackFrame::getMethodName)
                .orElse("UnknownMethod");
    }
}
