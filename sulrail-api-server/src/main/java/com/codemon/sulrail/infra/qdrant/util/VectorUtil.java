package com.codemon.sulrail.infra.qdrant.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Slf4j
public class VectorUtil {
    public static List<Float> mergeVectorsByRatio(List<Float> vector1, List<Float> vector2, int ratio1, int ratio2) {
        if (vector1.size() != vector2.size()) {
            throw new IllegalArgumentException("벡터 크기가 다릅니다.");
        }

        List<Float> merged = new ArrayList<>(vector1.size());
        int totalRatio = ratio1 + ratio2;

        for (int i = 0; i < vector1.size(); i++) {
            float v1 = vector1.get(i);
            float v2 = vector2.get(i);
            float mergedValue = (v1 * ratio1 + v2 * ratio2) / totalRatio;
            merged.add(mergedValue);
        }

        return merged;
    }
}
