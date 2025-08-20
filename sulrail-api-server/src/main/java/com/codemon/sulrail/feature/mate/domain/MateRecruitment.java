package com.codemon.sulrail.feature.mate.domain;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.MateErrorCode;
import com.codemon.sulrail.feature.schedule.domain.Plan;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class MateRecruitment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mate_recruitment_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "start_plan_id", nullable = false)
    private Plan startPlan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "end_plan_id", nullable = false)
    private Plan endPlan;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String content;

    private Short maximumPeople;

    private Integer budget;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GenderFilter genderFilter;

    @Column(nullable = false)
    private Short minimumAgeFilter;

    @Column(nullable = false)
    private Short maximumAgeFilter;

    @Enumerated(EnumType.STRING)
    private MateStyle style;

    @Column(nullable = false)
    private Boolean isClosed;

    @Column(nullable = false)
    private Short leftSeat;

    @Column(nullable = false)
    private String image;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private Boolean isDeleted;

    @Builder
    public MateRecruitment(Plan startPlan, Plan endPlan, String title, String content, Integer budget,
                           Short maximumPeople, GenderFilter genderFilter, Short minimumAgeFilter, Short maximumAgeFilter, MateStyle style, String image) {
        this.startPlan = startPlan;
        this.endPlan = endPlan;
        this.title = title;
        this.content = content;
        this.maximumPeople = maximumPeople;
        this.budget = budget;
        this.genderFilter = genderFilter;
        this.minimumAgeFilter = minimumAgeFilter;
        this.maximumAgeFilter = maximumAgeFilter;
        this.style = style;
        this.image = image;
        this.isClosed = false;
        this.leftSeat = (short) (maximumPeople - 1);
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        this.isDeleted = false;
    }

    public void fillSeat() {
        if (this.leftSeat == 0) {
            throw new SulrailException(MateErrorCode.CONFLICT_SEAT_FULL);
        }

        this.leftSeat--;
        if (this.leftSeat == 0) {
            isClosed = true;
        }
    }

    public void freeSeat() {
        if (this.leftSeat == this.maximumPeople - 1) {
            return;
        }

        if (this.leftSeat == 0) {
            this.isClosed = false;
        }
        this.leftSeat++;
    }

    public void editPlan(Plan start, Plan end) {
        if (start.getDate().isAfter(end.getDate())
                || start.getDate().equals(end.getDate()) && start.getSequence() > end.getSequence()) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_DURATION_ORDER);
        }

        this.startPlan = start;
        this.endPlan = end;
        this.updatedAt = LocalDateTime.now();
    }

    public void editTitle(String title) {
        this.title = title;
        this.updatedAt = LocalDateTime.now();
    }

    public void editContent(String content) {
        this.content = content;
        this.updatedAt = LocalDateTime.now();
    }

    public void editMaximumPeople(Short maximumPeople) {
        if (this.leftSeat < this.maximumPeople - maximumPeople) {
            throw new SulrailException(MateErrorCode.CONFLICT_LACK_SEAT);
        }

        this.leftSeat = (short) (this.leftSeat - this.maximumPeople + maximumPeople);
        this.maximumPeople = maximumPeople;
        this.updatedAt = LocalDateTime.now();
    }

    public void editBudget(Integer budget) {
        this.budget = budget;
        this.updatedAt = LocalDateTime.now();
    }

    public void editGenderFilter(GenderFilter genderFilter) {
        this.genderFilter = genderFilter;
        this.updatedAt = LocalDateTime.now();
    }

    public void editAgeFilter(Short minAge, Short maxAge) {
        this.minimumAgeFilter = minAge;
        this.maximumAgeFilter = maxAge;
        this.updatedAt = LocalDateTime.now();
    }
}
