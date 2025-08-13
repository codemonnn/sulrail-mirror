package com.codemon.sulrail.schedule.domain;

import com.codemon.sulrail.schedule.application.option.CompanionType;
import com.codemon.sulrail.schedule.application.option.ScheduleStyle;
import com.codemon.sulrail.schedule.application.option.TravelTheme;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import java.time.LocalDate;
import java.util.List;

@RedisHash(value = "AiCreationRequest", timeToLive = 60 * 60)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public class AiCreation {
    @Id
    private Long scheduleId;
    private Long requesterId;
    private String title;
    private LocalDate start;
    private LocalDate end;
    private List<String> codes;
    private TravelTheme travelTheme;
    private CompanionType companionType;
    private ScheduleStyle scheduleStyle;

    @Builder
    public AiCreation(
            Long scheduleId,
            Long requesterId,
            String title,
            LocalDate start,
            LocalDate end,
            List<String> codes,
            TravelTheme travelTheme,
            CompanionType companionType,
            ScheduleStyle scheduleStyle
    ) {
        this.scheduleId = scheduleId;
        this.requesterId = requesterId;
        this.title = title;
        this.start = start;
        this.end = end;
        this.codes = codes;
        this.travelTheme = travelTheme;
        this.companionType = companionType;
        this.scheduleStyle = scheduleStyle;
    }

    public boolean isOwnedBy(Long requesterId) {
        return this.requesterId.equals(requesterId);
    }
}
