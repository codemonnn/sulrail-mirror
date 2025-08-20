package com.codemon.sulrail.feature.mate.domain;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
public class BookmarkId implements Serializable {
    private Long memberId;
    private Long mateRecruitmentId;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o instanceof BookmarkId other) {
            return Objects.equals(memberId, other.memberId) && Objects.equals(mateRecruitmentId, other.mateRecruitmentId);
        }

        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId, mateRecruitmentId);
    }
}
