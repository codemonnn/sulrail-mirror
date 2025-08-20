package com.codemon.sulrail.feature.chat.domain;

import com.codemon.sulrail.feature.mate.domain.MateRecruitment;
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
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class ChatRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chat_room_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mate_recruitment_id", nullable = false)
    private MateRecruitment mateRecruitment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChatRoomType chatRoomType;

    @Column
    private String title;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public ChatRoom(MateRecruitment mateRecruitment, ChatRoomType chatRoomType) {
        this.mateRecruitment = mateRecruitment;
        this.chatRoomType = chatRoomType;
        this.title = chatRoomType == ChatRoomType.APPLY ? null : mateRecruitment.getTitle();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public void editTitle(String title) {
        this.title = title;
        this.updatedAt = LocalDateTime.now();
    }
}
