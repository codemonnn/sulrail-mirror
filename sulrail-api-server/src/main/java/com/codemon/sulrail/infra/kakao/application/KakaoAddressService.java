package com.codemon.sulrail.infra.kakao.application;

import com.codemon.sulrail.infra.kakao.application.dto.TransformCoordinateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Service
@Slf4j
public class KakaoAddressService implements AddressService {
    private final String KAKAO_API_URL = "https://dapi.kakao.com/v2/local/search/address.json";
    private final String KAKAO_AUTH_PREFIX = "KakaoAK ";

    @Value("${kakao.rest-key}")
    private String KAKAO_API_KEY;

    public TransformCoordinateResult transformAddressToCoordinate(String address) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", KAKAO_AUTH_PREFIX + KAKAO_API_KEY);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        String requestUrl = UriComponentsBuilder.fromUriString(KAKAO_API_URL)
                .queryParam("query", address)
                .build(false)
                .toUriString();

        ResponseEntity<KakaoSearchAddressResponse> response = restTemplate.exchange(
                requestUrl,
                HttpMethod.GET,
                entity,
                KakaoSearchAddressResponse.class
        );

        KakaoSearchAddressResponse.Document document = response.getBody().documents.getFirst();
        if (document == null) {
            return new TransformCoordinateResult(null, null);
        }

        return new TransformCoordinateResult(Double.parseDouble(document.y), Double.parseDouble(document.x));
    }

    // KAKAO API 응답 DTO
    record KakaoSearchAddressResponse(
            Meta meta,
            List<Document> documents
    ) {
        record Meta(
                Integer total_count,
                Integer pageable_count,
                Boolean is_end
        ) {}

        record Document(
                String address_name,
                String address_type,
                String x,
                String y
        ) {}
    }
}
