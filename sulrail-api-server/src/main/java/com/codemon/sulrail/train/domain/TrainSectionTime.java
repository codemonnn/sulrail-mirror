package com.codemon.sulrail.train.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

@RedisHash(value = "TrainMinTravelTime", timeToLive = 60 * 60 * 24 * 7)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public class TrainSectionTime {
    @Id
    private String id;
    private String departureStationCode;
    private String arrivalStationCode;
    private Long sectionTime;

    public TrainSectionTime(String departureStationCode, String arrivalStationCode, Long sectionTime) {
        this.id = departureStationCode + ":" + arrivalStationCode;
        this.departureStationCode = departureStationCode;
        this.arrivalStationCode = arrivalStationCode;
        this.sectionTime = sectionTime;
    }

    public static String toId(String departureStationCode, String arrivalStationCode) {
        return departureStationCode + ":" + arrivalStationCode;
    }
}
