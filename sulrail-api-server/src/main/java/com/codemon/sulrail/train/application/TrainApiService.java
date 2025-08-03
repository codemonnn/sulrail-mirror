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

    // 열차 API 호출 메서드 예시
    public List<TrainRouteResult> getTrainRouteList(String apiUrl) {
        // 1. 최종 호출 URL을 반드시 로그로 남김!
        log.info("🚂 [TAGO] 최종 호출 URL: {}", apiUrl);

        // 2. 먼저 XML 응답 원문을 String으로 받아서 로그로 남김 (디버깅용!)
        String xmlString = restTemplate.getForObject(apiUrl, String.class);
        log.info("🚂 [TAGO] 실제 API XML 응답: {}", xmlString);

        // 3. 실제 파싱은 객체로 (이 부분에서 파싱 문제시 xmlString을 따로 파싱해볼 수도 있음)
        TrainApiResponse response = restTemplate.getForObject(apiUrl, TrainApiResponse.class);

        // 4. 기존 로직 그대로!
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

        // 5. 변환 및 리턴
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
