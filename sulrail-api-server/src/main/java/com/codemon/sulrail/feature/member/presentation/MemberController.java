package com.codemon.sulrail.feature.member.presentation;

import com.codemon.sulrail.feature.member.application.command.CheckUsernameUniquenessCommand;
import com.codemon.sulrail.feature.member.application.command.EditMemberCommand;
import com.codemon.sulrail.feature.member.application.command.EditProfileImageCommand;
import com.codemon.sulrail.feature.member.application.command.SignUpCommand;
import com.codemon.sulrail.feature.member.application.result.CheckNicknameUniquenessResult;
import com.codemon.sulrail.feature.member.application.result.CheckUsernameUniquenessResult;
import com.codemon.sulrail.feature.member.application.result.SearchMemberResult;
import com.codemon.sulrail.feature.member.presentation.request.EditMemberRequest;
import com.codemon.sulrail.feature.member.presentation.request.EditProfileImageRequest;
import com.codemon.sulrail.feature.member.presentation.request.RegisterFcmTokenRequest;
import com.codemon.sulrail.feature.member.presentation.request.SignUpRequest;
import com.codemon.sulrail.feature.member.presentation.response.CheckNicknameUniquenessResponse;
import com.codemon.sulrail.feature.member.presentation.response.CheckUsernameUniquenessResponse;
import com.codemon.sulrail.feature.member.presentation.response.EditMemberResponse;
import com.codemon.sulrail.feature.member.presentation.response.EditProfileImageResponse;
import com.codemon.sulrail.feature.member.presentation.response.RegisterFcmTokenResponse;
import com.codemon.sulrail.feature.member.presentation.response.SearchMemberResponse;
import com.codemon.sulrail.feature.member.presentation.response.SignUpResponse;
import com.codemon.sulrail.feature.member.presentation.response.WithdrawMemberResponse;
import com.codemon.sulrail.feature.member.application.MemberService;
import com.codemon.sulrail.feature.notification.application.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "사용자")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/user")
public class MemberController {
    private final MemberService memberService;
    private final NotificationService notificationService;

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

    @PostMapping("/sign-up")
    public ResponseEntity<SignUpResponse> signUp(@ModelAttribute @Valid SignUpRequest request) {
        SignUpCommand command = request.toCommand();

        memberService.signUp(command);

        return ResponseEntity.ok(new SignUpResponse(true));
    }

    @PostMapping("/fcm-token")
    public ResponseEntity<RegisterFcmTokenResponse> registerFcmToken(@RequestBody @Valid RegisterFcmTokenRequest request) {
        notificationService.registerFcmToken(request.token());

        return ResponseEntity.ok(new RegisterFcmTokenResponse(true));
    }

    @GetMapping("/{user-id}/info")
    public ResponseEntity<SearchMemberResponse> searchMember(@PathVariable("user-id") Long userId) {
        SearchMemberResult result = memberService.searchMember(userId);

        return ResponseEntity.ok(SearchMemberResponse.from(result));
    }

    @PatchMapping("/info")
    public ResponseEntity<EditMemberResponse> editMember(@Valid @ModelAttribute EditMemberRequest request) {
        EditMemberCommand command = request.toCommand();

        memberService.editMember(command);
        return ResponseEntity.ok(new EditMemberResponse(true));
    }

    @PatchMapping("/image")
    public ResponseEntity<EditProfileImageResponse> editProfileImage(@Valid @ModelAttribute EditProfileImageRequest request) {
        EditProfileImageCommand command = request.toCommand();
        memberService.editProfileImage(command);
        return ResponseEntity.ok(new EditProfileImageResponse(true));

    }

    @PatchMapping
    public ResponseEntity<WithdrawMemberResponse> withdrawMember(){
        memberService.withdrawMember();
        return ResponseEntity.ok(new WithdrawMemberResponse(true));
    }
}
