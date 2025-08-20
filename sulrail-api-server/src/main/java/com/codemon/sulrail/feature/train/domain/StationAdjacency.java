package com.codemon.sulrail.feature.train.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@RedisHash(value = "StationAdjacencyInfo", timeToLive = 60 * 60 * 24 * 7)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public class StationAdjacency {
    public static final Long INF = Long.MAX_VALUE >> 1;

    @Id
    private String stationCode;
    private Map<String, Info> infos;

    public StationAdjacency(String stationCode) {
        this.stationCode = stationCode;
        this.infos = new HashMap<>();
        this.infos.put(stationCode, new Info(INF, true, "UNKNOWN", LocalDateTime.MAX));
    }

    /**
     * 해당 역으로 갈 수 없다면 minimumSectionTime을 StationAdjacency.INF로 넣어주세요.
     * @param arrStationCode
     * @param minimumSectionTime
     */
    public void upsertInfo(String arrStationCode, Long minimumSectionTime) {
        this.infos.put(arrStationCode, new Info(minimumSectionTime, false, null, LocalDateTime.now()));
    }

    /**
     * 해당 역으로 갈 수 없다면 minimumSectionTime을 StationAdjacency.INF로 넣어주세요.
     * @param arrStationCode
     * @param minimumSectionTime
     * @param transitStationCode
     */
    public void upsertInfo(String arrStationCode, Long minimumSectionTime, String transitStationCode) {
        this.infos.put(arrStationCode, new Info(minimumSectionTime, true, transitStationCode, LocalDateTime.now()));
    }

    public record Info(
            Long minimumSectionTime,
            Boolean isTransfer,
            String transitStationCode,
            LocalDateTime updatedAt
    ) {
       public boolean isMovable() {
           return !INF.equals(minimumSectionTime);
       }
    }
}
