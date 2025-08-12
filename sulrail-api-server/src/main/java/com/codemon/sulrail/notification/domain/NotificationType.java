package com.codemon.sulrail.notification.domain;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum NotificationType {
    REMIND("설레일 준비 되셨나요?", "내일 여행을 출발합니다! 체크리스트를 확인하고 일정을 확인해 보세요");

    private String title;
    private String body;
}
