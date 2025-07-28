package com.codemon.sulrail.member.presentation;

import com.codemon.sulrail.member.application.MemberService;
import com.codemon.sulrail.member.application.command.CheckUsernameUniquenessCommand;
import com.codemon.sulrail.member.application.command.SignUpCommand;
import com.codemon.sulrail.member.application.result.CheckNicknameUniquenessResult;
import com.codemon.sulrail.member.application.result.CheckUsernameUniquenessResult;
import com.codemon.sulrail.member.presentation.request.SignUpRequest;
import com.codemon.sulrail.member.presentation.response.CheckNicknameUniquenessResponse;
import com.codemon.sulrail.member.presentation.response.CheckUsernameUniquenessResponse;
import com.codemon.sulrail.member.presentation.response.SignUpResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/user")
public class MemberController {
    private final MemberService memberService;

    @GetMapping("/username/uniqueness")
    public ResponseEntity<CheckUsernameUniquenessResponse> checkUsernameUniqueness(@RequestParam String key, @RequestParam String username) {
        CheckUsernameUniquenessResult result = memberService.checkUsernameUniqueness(
                new CheckUsernameUniquenessCommand(key, username)
        );

        return ResponseEntity.ok(new CheckUsernameUniquenessResponse(true, result.isUnique()));
    }

    @GetMapping("/nickname/uniqueness")
    public ResponseEntity<CheckNicknameUniquenessResponse> checkNicknameUniqueness(@RequestParam String nickname) {
        CheckNicknameUniquenessResult result = memberService.checkNicknameUniqueness(nickname);

        return ResponseEntity.ok(new CheckNicknameUniquenessResponse(true, result.isUnique()));
    }

    @PostMapping
    public ResponseEntity<SignUpResponse> signUp(@ModelAttribute SignUpRequest request) {
        SignUpCommand command = new SignUpCommand(
                request.phone(),
                request.name(),
                request.nickname(),
                request.gender(),
                request.birthDate(),
                request.introduction(),
                request.mbti(),
                request.profile(),
                request.key()
        );

        memberService.signUp(command);

        return ResponseEntity.ok(new SignUpResponse(true));
    }
}
