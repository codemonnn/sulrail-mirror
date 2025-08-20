package com.codemon.sulrail.feature.member.persistence.po;

import com.codemon.sulrail.infra.qdrant.domain.VData;
import com.codemon.sulrail.feature.member.domain.Gender;
import io.qdrant.client.grpc.JsonWithInt;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Map;

import static io.qdrant.client.ValueFactory.value;

@Getter
public class VMember extends VData {
    private Integer age;
    private Gender gender;
    private String mbti;

    @Builder
    protected VMember(Long id, List<Float> textVector,
                      Integer age, Gender gender, String mbti) {
        super(id, textVector);
        this.age = age;
        this.gender = gender;
        this.mbti = mbti == null ? "아직 기입되지 않음" : mbti;
    }

    @Override
    public Map<String, JsonWithInt.Value> getPayload() {
        return Map.of(
                "age", value(age),
                "gender", value(gender.name()),
                "mbti", value(mbti)
        );
    }
}
