package com.codemon.sulrail.feature.schedule.domain;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.feature.member.domain.Member;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "BASE_PLAN")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "plan_type", discriminatorType = DiscriminatorType.STRING)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Plan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "base_plan_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @Column(nullable = false)
    private LocalDate date;

    @Column
    private LocalTime startTime;

    @Column(nullable = false)
    private Double sequence;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private Boolean isDeleted;

    protected Plan(Schedule schedule, LocalDate date, LocalTime startTime, Double sequence) {
        this.schedule = schedule;
        this.date = date;
        this.startTime = startTime;
        this.sequence = sequence;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        this.isDeleted = false;
    }

    public void updateSequence(Member member, Double sequence) {
        validateUpdateRequest(member);

        this.updatedAt = LocalDateTime.now();
        this.sequence = sequence;
    }

    public void updateTime(Member member, LocalTime startTime) {
        validateUpdateRequest(member);

        this.updatedAt = LocalDateTime.now();
        this.startTime = startTime;
    }

    public void delete(Member member) {
        if (!this.schedule.isOwnedBy(member)) {
            throw new SulrailException(ScheduleErrorCode.FORBIDDEN);
        }
        if (this.isDeleted) {
            throw new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID, this.id.toString());
        }
        this.isDeleted = true;
        this.updatedAt = LocalDateTime.now();
    }

    protected void setUpdatedAtAsNow() {
        this.updatedAt = LocalDateTime.now();
    }

    protected void validateUpdateRequest(Member member) {
        if (this.isDeleted) {
            throw new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID, this.id.toString());
        }

        if (!this.schedule.isOwnedBy(member)) {
            throw new SulrailException(ScheduleErrorCode.FORBIDDEN);
        }
    }
}
