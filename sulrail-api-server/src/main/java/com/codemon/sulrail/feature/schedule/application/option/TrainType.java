package com.codemon.sulrail.feature.schedule.application.option;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Optional;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum TrainType {
    KTX("KTX"),
    KTX_SCH("KTX-산천"),
    ITX_SMU("ITX-새마을"),
    ITX_CHCH("ITX-청춘"),
    ITX_MU("ITX-마음"),
    MGHH("무궁화호"),
    NRR("누리로"),
    SRT("SRT"),
    UNKNOWN("UNKNOWN");

    private final String grade;

    public static Optional<TrainType> getByGrade(String grade) {
        for (TrainType value : TrainType.values()) {
            if (value.getGrade() != null && value.getGrade().equals(grade)) {
                return Optional.of(value);
            }
        }

        return Optional.empty();
    }
}
