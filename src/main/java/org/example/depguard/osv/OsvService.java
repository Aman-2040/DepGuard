package org.example.depguard.osv;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class OsvService {

    private final RestClient restClient;

    public OsvService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.osv.dev")
                .build();
    }

    public OsvQueryResponse checkVulnerability(OsvQueryRequest request) {
        return restClient.post()
                .uri("/v1/query")
                .body(request)
                .retrieve()
                .body(OsvQueryResponse.class);
    }
}