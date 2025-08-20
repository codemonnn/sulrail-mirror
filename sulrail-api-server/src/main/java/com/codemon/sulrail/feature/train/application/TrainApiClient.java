package com.codemon.sulrail.feature.train.application;

import com.codemon.sulrail.feature.train.application.result.TrainRouteResult;
import com.codemon.sulrail.feature.train.persistence.TrainScheduleRepository;
import com.codemon.sulrail.feature.train.presentation.response.TrainApiResponse;
import com.codemon.sulrail.feature.train.domain.TrainSchedule;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class TrainApiClient {
    private final TrainScheduleRepository trainScheduleRepository;
    private final RestTemplate trainApiRestTemplate;
    private final ObjectMapper objectMapper;

    @Value("${external.api.train-url}")
    private String trainApiUrl;

    @Value("${external.api.key}")
    private String serviceKey;

    public TrainRouteResult getTrainSchedule(String depPlaceCode, String arrPlaceCode, String depDate, int numOfRows) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(trainApiUrl)
                .queryParam("serviceKey", serviceKey)
                .queryParam("depPlaceId", depPlaceCode)
                .queryParam("arrPlaceId", arrPlaceCode)
                .queryParam("depPlandTime", depDate)
                .queryParam("_type", "json")
                .queryParam("numOfRows", numOfRows)
                .queryParam("pageNo", 1);

        URI uri = builder.build(true).toUri();

        TrainSchedule trainSchedule = trainScheduleRepository.findById(uri.toString())
                .orElseGet(() -> {
                    String bodyString = fetchFromApi(uri);
                    Long ttl = calculateTtl(depDate);
                    TrainSchedule newTrainSchedule = new TrainSchedule(uri.toString(), bodyString, ttl);
                    trainScheduleRepository.save(newTrainSchedule);
                    return newTrainSchedule;
                });

        String bodyString = trainSchedule.getResponseBodyString();

        try {
            TrainApiResponse apiResponse = objectMapper.readValue(bodyString, TrainApiResponse.class);

            List<TrainRouteResult.Route> routes = List.of();
            if (apiResponse != null &&
                    apiResponse.getResponse() != null &&
                    apiResponse.getResponse().getBody() != null &&
                    apiResponse.getResponse().getBody().getItems() != null &&
                    apiResponse.getResponse().getBody().getItems().getItem() != null
            ) {
                routes = apiResponse.getResponse().getBody().getItems().getItem().stream()
                        .map(TrainRouteResult.Route::from)
                        .toList();
            }

            return TrainRouteResult.only(routes);

        } catch (Exception e) {
            return TrainRouteResult.only(List.of());
        }
    }

    private String fetchFromApi(URI uri) {
        ResponseEntity<String> response = trainApiRestTemplate.getForEntity(uri, String.class);
        return response.getBody();
    }

    private Long calculateTtl(String yyyymmdd) {
        LocalDate targetDate = LocalDate.parse(yyyymmdd, DateTimeFormatter.ofPattern("yyyyMMdd"));
        LocalDateTime midnight = targetDate.plusDays(1).atStartOfDay();
        long seconds = Duration.between(LocalDateTime.now(), midnight).getSeconds();
        return Math.max(seconds, 0);
    }
}