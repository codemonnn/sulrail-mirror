package com.codemon.sulrail.feature.notification.domain;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum NotificationType {
    REMIND("설렐 준비 되셨나요?", "내일 여행을 출발합니다! 체크리스트를 확인하고 일정을 확인해 보세요"),
    BOOK_TRAIN("곧 내일로 패스 구매 오픈!", "오늘 자정부터 내일로 패스를 구매할 수 있어요! 미리 준비해두시면 좋아요"),
    CHAT_DATA(null, null);

    private final String title;
    private final String body;
}
