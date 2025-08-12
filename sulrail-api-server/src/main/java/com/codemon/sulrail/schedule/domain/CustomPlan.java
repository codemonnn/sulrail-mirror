package com.codemon.sulrail.schedule.domain;

import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.schedule.constant.PlanTypeConstant;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@DiscriminatorValue(value = PlanTypeConstant.CUSTOM)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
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
    public CustomPlan(Schedule schedule, LocalDate date, LocalTime startTime, Double sequence,
                      String title, String content, String address,
                      Double latitude, Double longitude) {
        super(schedule, date, startTime, sequence);
        this.title = title;
        this.content = content;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public void updateTitle(String title, Member member) {
        validateUpdateRequest(member);

        this.title = title;
        setUpdatedAtAsNow();
    }

    public void updateContent(String content, Member member) {
        validateUpdateRequest(member);

        this.content = content;
        setUpdatedAtAsNow();
    }

    public void updateAddress(String address, Member member) {
        validateUpdateRequest(member);

        this.address = address;
        setUpdatedAtAsNow();
    }

    public void updateLatitude(Double latitude, Member member) {
        validateUpdateRequest(member);

        this.latitude = latitude;
        setUpdatedAtAsNow();
    }

    public void updateLatitude(Double latitude) {
        this.latitude = latitude;
        setUpdatedAtAsNow();
    }

    public void updateLongitude(Double longitude, Member member) {
        validateUpdateRequest(member);

        this.longitude = longitude;
        setUpdatedAtAsNow();
    }

    public void updateLongitude(Double longitude) {
        this.longitude = longitude;
        setUpdatedAtAsNow();
    }
}
