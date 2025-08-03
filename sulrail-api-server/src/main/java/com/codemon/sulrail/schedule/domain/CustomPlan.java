package com.codemon.sulrail.schedule.domain;

import com.codemon.sulrail.schedule.constant.PlanTypeConstant;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue(value = PlanTypeConstant.CUSTOM)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomPlan extends Plan {

    @Column(nullable = false)
    private String title;

    @Column
    private String content;

    @Column
    private String address;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Builder
    public CustomPlan(Schedule schedule, java.time.LocalDateTime date, Double sequence,
                      String title, String content, String address,
                      Double latitude, Double longitude) {
        super(schedule, date, sequence);
        this.title = title;
        this.content = content;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
    }
}
