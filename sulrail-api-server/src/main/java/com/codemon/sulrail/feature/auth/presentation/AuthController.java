package com.codemon.sulrail.feature.auth.presentation;

import com.codemon.sulrail.feature.auth.application.AuthService;
import com.codemon.sulrail.feature.auth.application.command.VerifyCodeCommand;
import com.codemon.sulrail.feature.auth.application.result.IssueCodeResult;
import com.codemon.sulrail.feature.auth.application.result.ReissueTokenResult;
import com.codemon.sulrail.feature.auth.presentation.request.IssueCodeRequest;
import com.codemon.sulrail.feature.auth.presentation.request.VerifyCodeRequest;
import com.codemon.sulrail.feature.auth.presentation.response.IssueCodeResponse;
import com.codemon.sulrail.feature.auth.presentation.response.ReissueTokenResponse;
import com.codemon.sulrail.feature.auth.presentation.response.SignOutResponse;
import com.codemon.sulrail.feature.auth.presentation.response.VerifyCodeResponse;
import com.codemon.sulrail.infra.web.util.CookieManager;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "인증")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class AuthController {
    private final AuthService authService;
    private final CookieManager cookieManager;

    @Value("${jwt.access.header}")
    private String accessTokenName;
    @Value("${jwt.refresh.header}")
    private String refreshTokenName;

    @PostMapping("/auth/issue-code")
    public ResponseEntity<IssueCodeResponse> issueCode(@RequestBody @Valid IssueCodeRequest request) {
        IssueCodeResult result = authService.issueVerificationCode(request.phone());

        return ResponseEntity.ok(new IssueCodeResponse(true, result.isSent()));
    }

    @PostMapping("/auth/verify-code")
    public ResponseEntity<VerifyCodeResponse> verifyCode(@RequestBody @Valid VerifyCodeRequest request) {
        VerifyCodeCommand command = request.toCommand();

        authService.verifyCode(command);

        return ResponseEntity.ok(new VerifyCodeResponse(true));
    }

    @PostMapping("/auth/token/reissue")
    public ResponseEntity<ReissueTokenResponse> reissueAccessToken(HttpServletRequest request) {
        String refreshToken = CookieManager.getCookieValue(refreshTokenName, request)
                .orElse(null);

        ReissueTokenResult result = authService.reissueAccessToken(refreshToken);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookieManager.generate(accessTokenName, result.accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE, cookieManager.generate(refreshTokenName, result.refreshToken()).toString())
                .body(new ReissueTokenResponse(true));
    }

    @PostMapping("/auth/sign-out")
    public ResponseEntity<SignOutResponse> signOut(HttpServletRequest request) {
        String accessToken = CookieManager.getCookieValue(accessTokenName, request)
                .orElse(null);
        String refreshToken = CookieManager.getCookieValue(refreshTokenName, request)
                .orElse(null);

        authService.signOut(accessToken, refreshToken);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookieManager.delete(accessTokenName).toString())
                .header(HttpHeaders.SET_COOKIE, cookieManager.delete(refreshTokenName).toString())
                .body(new SignOutResponse(true));
    }
}
