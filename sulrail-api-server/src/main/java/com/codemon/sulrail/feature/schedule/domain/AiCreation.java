package com.codemon.sulrail.feature.schedule.domain;

import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.schedule.application.command.CreateAiScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.option.CompanionType;
import com.codemon.sulrail.feature.schedule.application.option.ScheduleStyle;
import com.codemon.sulrail.feature.schedule.application.option.TravelTheme;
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
    private String aiCreationId;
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
            String aiCreationId,
            Long requesterId,
            String title,
            LocalDate start,
            LocalDate end,
            List<String> codes,
            TravelTheme travelTheme,
            CompanionType companionType,
            ScheduleStyle scheduleStyle
    ) {
        this.aiCreationId = aiCreationId;
        this.requesterId = requesterId;
        this.title = title;
        this.start = start;
        this.end = end;
        this.codes = codes;
        this.travelTheme = travelTheme;
        this.companionType = companionType;
        this.scheduleStyle = scheduleStyle;
    }

    public boolean isOwnedBy(Member requester) {
        return this.requesterId.equals(requester.getId());
    }

    public static AiCreation from(String aiCreationId, Member requester, CreateAiScheduleCommand command) {
        return AiCreation.builder()
                .aiCreationId(aiCreationId)
                .requesterId(requester.getId())
                .title(command.title())
                .start(command.start())
                .end(command.end())
                .codes(command.codes())
                .travelTheme(command.travelTheme())
                .companionType(command.companionType())
                .scheduleStyle(command.scheduleStyle())
                .build();
    }

    public CreateAiScheduleCommand toCreateAiScheduleCommand() {
        return new CreateAiScheduleCommand(
                this.getTitle(),
                this.getStart(),
                this.getEnd(),
                this.getCodes(),
                this.getTravelTheme(),
                this.getCompanionType(),
                this.getScheduleStyle()
        );
    }
}
