package com.codemon.sulrail.feature.chat.domain;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.ChatErrorCode;
import com.codemon.sulrail.feature.member.domain.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@ToString
public class Participant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "participant_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_room_id", nullable = false)
    private ChatRoom chatRoom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false)
    private LocalDateTime lastVisitedAt;

    @Column(nullable = false)
    private Boolean isMuted;

    @Column(nullable = false)
    private Boolean isLeft;

    @Column(nullable = false)
    private Boolean doneReview;

    @Column(nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    @Column(nullable = false)
    private LocalDateTime lastUpdatedAt;

    public Participant(ChatRoom chatRoom, Member member) {
        this.chatRoom = chatRoom;
        this.member = member;
        this.isMuted = false;
        this.isLeft = false;
        this.doneReview = false;
        this.joinedAt = LocalDateTime.now();
        this.lastVisitedAt = this.joinedAt;
        this.lastUpdatedAt = this.joinedAt;
    }

    public void joinToChatRoomAgain() {
        if (!this.isLeft) {
            throw new SulrailException(ChatErrorCode.CONFLICT_ALREADY_JOIN);
        }
        this.isLeft = false;
        this.isMuted = false;
        this.joinedAt = LocalDateTime.now();
        this.lastVisitedAt = this.joinedAt;
        this.lastUpdatedAt = this.joinedAt;
    }

    public void exit() {
        if (this.isLeft) {
            throw new SulrailException(ChatErrorCode.CONFLICT_ALREADY_LEFT);
        }

        this.isLeft = true;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    public void visit() {
        this.lastVisitedAt = LocalDateTime.now();
        this.lastUpdatedAt = lastVisitedAt;
    }

    public void doReview() {
        this.doneReview = true;
    }
}
