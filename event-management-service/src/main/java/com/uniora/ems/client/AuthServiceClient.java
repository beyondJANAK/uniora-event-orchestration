package com.uniora.ems.client;

import com.uniora.ems.dto.res.AuthUserRes;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.utils.web_client.MonoWebClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthServiceClient {

    private final MonoWebClient monoWebClient;

    @Value("${services.auth-service.url:http://localhost:8090}")
    private String authServiceUrl;

    public AuthUserRes getUserById(Long id) {
        try {
            GlobalApiRes<AuthUserRes> response = monoWebClient
                    .doGet(new ParameterizedTypeReference<GlobalApiRes<AuthUserRes>>() {}, authServiceUrl + "/api/v1/internal/users/" + id)
                    .block();
            return response != null ? response.getData() : null;
        } catch (Exception e) {
            log.error("Failed to fetch user info for userId={}: {}", id, e.getMessage());
            return null;
        }
    }

    public AuthUserRes searchByEmailOrPhone(String query) {
        try {
            String url = authServiceUrl + "/api/v1/internal/users/search?query=" + URLEncoder.encode(query, StandardCharsets.UTF_8);
            GlobalApiRes<AuthUserRes> response = monoWebClient
                    .doGet(new ParameterizedTypeReference<GlobalApiRes<AuthUserRes>>() {}, url)
                    .block();
            return response != null ? response.getData() : null;
        } catch (Exception e) {
            log.error("Failed to search user by query={}: {}", query, e.getMessage());
            return null;
        }
    }
}
