package com.codemon.sulrail.feature.schedule.application.option;

import com.codemon.sulrail.feature.schedule.persistence.PlanRepository;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum PlanDirection {
    PREV {
        @Override
        public SequencePair getRange(PlanRepository repo, Long scheduleId, LocalDate date, double anchorSeq) {
            return new SequencePair(repo.findPrevSequence(scheduleId, date, anchorSeq).orElse(0d), anchorSeq);
        }
    },
    NEXT {
        @Override
        public SequencePair getRange(PlanRepository repo, Long scheduleId, LocalDate date, double anchorSeq) {
            return new SequencePair(anchorSeq, repo.findNextSequence(scheduleId, date, anchorSeq).orElse(Double.MAX_VALUE));
        }
    };

    public abstract SequencePair getRange(PlanRepository repo, Long scheduleId, LocalDate date, double anchorSeq);
}
