package com.codemon.sulrail.feature.member.application.command;

public record EditMemberCommand(
        String nickname,
        String introduction,
        String mbti
) {

}
