package com.codemon.sulrail.train.application;

import com.codemon.sulrail.train.presentation.response.TrainApiResponse;
import com.codemon.sulrail.train.application.result.TrainRouteResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainApiService {

    private final RestTemplate restTemplate;

    public List<TrainRouteResult> getTrainRouteList(String apiUrl) {

        String xmlString = restTemplate.getForObject(apiUrl, String.class);
        log.info("🚂 [TAGO] 실제 API XML 응답: {}", xmlString);

        TrainApiResponse response = restTemplate.getForObject(apiUrl, TrainApiResponse.class);

        if (response == null) {
            log.warn("API 응답 자체가 null입니다.");
            return Collections.emptyList();
        }

        TrainApiResponse.Body body = response.getBody();
        if (body == null || body.getItems() == null) {
            log.warn("API 응답의 Items가 null입니다.");
            log.info("응답 헤더: resultCode={}, resultMsg={}",
                    response.getHeader() != null ? response.getHeader().getResultCode() : null,
                    response.getHeader() != null ? response.getHeader().getResultMsg() : null
            );
            return Collections.emptyList();
        }

        List<TrainApiResponse.Item> items = body.getItems().getItem();
        if (items == null || items.isEmpty()) {
            log.info("API 응답에 포함된 아이템이 없습니다.");
            return Collections.emptyList();
        }

        return items.stream()
                .map(item -> new TrainRouteResult(
                        item.getTrainNo(),             // camelCase getter
                        item.getDepPlaceName(),
                        item.getArrPlaceName(),
                        item.getDepPlanTime(),
                        item.getArrPlanTime(),
                        item.getTrainGradeName(),
                        item.getAdultCharge()
                ))
                .collect(Collectors.toList());
    }
}
