package com.codemon.sulrail.auth.presentation;

import com.codemon.sulrail.auth.application.AuthService;
import com.codemon.sulrail.auth.application.command.VerifyCodeCommand;
import com.codemon.sulrail.auth.application.result.IssueCodeResult;
import com.codemon.sulrail.auth.presentation.request.IssueCodeRequest;
import com.codemon.sulrail.auth.presentation.request.VerifyCodeRequest;
import com.codemon.sulrail.auth.presentation.response.IssueCodeResponse;
import com.codemon.sulrail.auth.presentation.response.VerifyCodeResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class AuthController {
    private final AuthService authService;

    @PostMapping("/auth/issue-code")
    public ResponseEntity<IssueCodeResponse> issueCode(@RequestBody @Valid IssueCodeRequest request) {
        IssueCodeResult result = authService.issueVerificationCode(request.phone());

        return ResponseEntity.ok(new IssueCodeResponse(true, result.isSent()));
    }

    @PostMapping("/auth/verify-code")
    public ResponseEntity<VerifyCodeResponse> verifyCode(@RequestBody @Valid VerifyCodeRequest request) {
        authService.verifyCode(new VerifyCodeCommand(request.username(), request.password(), request.phone(), request.code()));

        return ResponseEntity.ok(new VerifyCodeResponse(true));
    }
}
