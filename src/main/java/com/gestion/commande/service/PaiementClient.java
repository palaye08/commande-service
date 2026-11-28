package com.gestion.commande.service;

import com.gestion.commande.dto.PaiementRequest;
import com.gestion.commande.dto.PaiementResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

// Client HTTP vers le microservice Paiement
@Component
public class PaiementClient {

    private final RestClient restClient;

    public PaiementClient(@Value("${paiement.service.url}") String paiementUrl) {
        this.restClient = RestClient.builder().baseUrl(paiementUrl).build();
    }

    public PaiementResponse payer(PaiementRequest request) {
        return restClient.post()
                .uri("/api/paiements")
                .body(request)
                .retrieve()
                .body(PaiementResponse.class);
    }
}
