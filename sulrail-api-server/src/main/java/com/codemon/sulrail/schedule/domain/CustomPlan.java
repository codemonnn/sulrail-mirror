package com.codemon.sulrail.schedule.domain;

import com.codemon.sulrail.schedule.constant.PlanTypeConstant;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue(value = PlanTypeConstant.CUSTOM)
public class CustomPlan extends Plan {
    @Column(nullable = false)
    private String title;

    private String content;

    private String address;

    private Double latitude;

    private Double longitude;
}
