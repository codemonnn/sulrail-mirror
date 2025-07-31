package com.codemon.sulrail.schedule.domain;

import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.schedule.constant.PlanTypeConstant;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue(value = PlanTypeConstant.PLACE)
public class PlacePlan extends Plan {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;
}
