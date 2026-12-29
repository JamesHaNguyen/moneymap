package com.moneymap.client;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonProperty;

@Component
public class MlServiceClient {

    public record Row(long id, double amount, String category) {
    }

    public record Score(long id, double score, @JsonProperty("is_anomaly") boolean isAnomaly) {
    }

    private final RestClient client;

    public MlServiceClient(@Value("${ml.service.url}") String url,
                           @Value("${ml.service.timeout-seconds}") int timeoutSeconds) {
        Duration timeout = Duration.ofSeconds(timeoutSeconds);
        HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(timeout)
            .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(timeout);
        this.client = RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }

    public List<Score> score(List<Row> rows) {
        Score[] result = client.post()
                .uri("/detect")
                .contentType(MediaType.APPLICATION_JSON)
                .body(rows)
                .retrieve()
                .body(Score[].class);
        return result == null ? List.of() : List.of(result);
    }
}