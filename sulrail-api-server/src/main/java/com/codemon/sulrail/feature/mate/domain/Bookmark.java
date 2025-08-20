package com.codemon.sulrail.feature.mate.domain;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Bookmark {
    @EmbeddedId
    private BookmarkId id;

    public Bookmark(Long memberId, Long mateRecruitmentId) {
        this.id = new BookmarkId(memberId, mateRecruitmentId);
    }
}
