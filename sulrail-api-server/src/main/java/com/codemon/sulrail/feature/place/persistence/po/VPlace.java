package com.codemon.sulrail.feature.place.persistence.po;

import com.codemon.sulrail.infra.qdrant.domain.VData;
import io.qdrant.client.grpc.JsonWithInt.Value;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Map;

import static io.qdrant.client.ValueFactory.value;

@Getter
public class VPlace extends VData {
    private String name;
    private String firstCategory;
    private String secondCategory;
    private Double latitude;
    private Double longitude;
    private String streetAddress;
    private String sdCode;
    private String sggCode;
    private String umdCode;
    private String summary;

    @Builder
    protected VPlace(
            Long id,
            List<Float> textVector,
            String name,
            String firstCategory,
            String secondCategory,
            Double latitude,
            Double longitude,
            String streetAddress,
            String sdCode,
            String sggCode,
            String umdCode,
            String summary
    ) {
        super(id, textVector);
        this.name = name;
        this.firstCategory = firstCategory;
        this.secondCategory = secondCategory;
        this.latitude = latitude;
        this.longitude = longitude;
        this.streetAddress = streetAddress;
        this.sdCode = sdCode;
        this.sggCode = sggCode;
        this.umdCode = umdCode;
        this.summary = summary;
    }

    @Override
    public Map<String, Value> getPayload() {
        return Map.of(
                "name", value(name),
                "firstCategory", value(firstCategory),
                "secondCategory", value(secondCategory),
                "location", value(Map.of("lat", value(latitude),"lon", value(longitude))),
                "streetAddress", value(streetAddress),
                "sdCode", value(sdCode),
                "sggCode", value(sggCode),
                "umdCode", value(umdCode),
                "summary", value(summary)
        );
    }
}
