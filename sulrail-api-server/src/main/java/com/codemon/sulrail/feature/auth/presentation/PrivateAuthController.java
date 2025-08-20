package com.codemon.sulrail.feature.auth.presentation;

import com.codemon.sulrail.feature.auth.application.AuthService;
import com.codemon.sulrail.feature.auth.application.command.VerifyCodeCommand;
import com.codemon.sulrail.feature.auth.presentation.request.VerifyCodeRequest;
import com.codemon.sulrail.feature.auth.presentation.response.VerifyCodeResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class PrivateAuthController {
    private final AuthService authService;

    @PostMapping("/private/auth/verify-code")
    public ResponseEntity<VerifyCodeResponse> verifyCode(@RequestBody @Valid VerifyCodeRequest request) {
        VerifyCodeCommand command = request.toCommand();

        authService.verifyCodeTrue(command);

        return ResponseEntity.ok(new VerifyCodeResponse(true));
    }

    @PostMapping(value = "/auth/sign-in/basic", consumes = "multipart/form-data")
    public ResponseEntity<Void> signIn(@RequestBody SignInRequest request) {
        return ResponseEntity.ok(null);
    }

    record SignInRequest(
            String username,
            String password
    ) {}
}
