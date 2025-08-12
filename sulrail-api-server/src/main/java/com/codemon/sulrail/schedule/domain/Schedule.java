package com.codemon.sulrail.schedule.domain;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.member.domain.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Schedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "schedule_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Member owner;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private Boolean aiCreated;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private Boolean isDeleted;

    @Builder
    public Schedule(Member owner, String title, LocalDate startDate, LocalDate endDate, Boolean aiCreated) {
        this.owner = owner;
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
        this.aiCreated = aiCreated;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        this.isDeleted = false;
    }

    public boolean isOwnedBy(Member member) {
        return this.owner.getId().equals(member.getId());
    }

    public void delete(Member member) {
        if (!isOwnedBy(member)) {
            throw new SulrailException(ScheduleErrorCode.FORBIDDEN);
        }
        if (this.isDeleted) {
            throw new SulrailException(ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, this.getId().toString());
        }
        this.isDeleted = true;
        touchUpdatedAt();
    }

    public void restoration(Member member) {
        if (!isOwnedBy(member)) {
            throw new SulrailException(ScheduleErrorCode.FORBIDDEN);
        }
        this.isDeleted = false;
        touchUpdatedAt();
    }

    private void touchUpdatedAt() {
        this.updatedAt = LocalDateTime.now();
    }
}
