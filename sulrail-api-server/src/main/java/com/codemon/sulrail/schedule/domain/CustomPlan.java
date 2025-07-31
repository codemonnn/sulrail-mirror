package com.codemon.sulrail.schedule.domain;

import com.codemon.sulrail.schedule.constant.PlanTypeConstant;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue(value = PlanTypeConstant.CUSTOM)
public class CustomPlan extends Plan {
    @Column(nullable = false)
    private String title;

    private String content;

    private String address;

    private Double latitude;

    private Double longitude;
}
