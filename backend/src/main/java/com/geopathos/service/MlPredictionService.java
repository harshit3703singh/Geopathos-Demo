package com.geopathos.service;

import com.geopathos.dto.MlPredictionRequest;
import com.geopathos.dto.MlPredictionResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class MlPredictionService {

    private final RestClient mlRestClient;

    public MlPredictionService(RestClient mlRestClient) {
        this.mlRestClient = mlRestClient;
    }

    public MlPredictionResponse predictPainScale(
            MlPredictionRequest request) {

        return mlRestClient.post()
                .uri("/predict")
                .body(request)
                .retrieve()
                .body(MlPredictionResponse.class);
    }
}
