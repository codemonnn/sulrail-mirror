package com.codemon.sulrail.schedule.persistence.po;

import io.qdrant.client.grpc.JsonWithInt.Value;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class VData {
    private Long id;
    private List<Float> textVector;

    public abstract Map<String, Value> getPayload();
}
