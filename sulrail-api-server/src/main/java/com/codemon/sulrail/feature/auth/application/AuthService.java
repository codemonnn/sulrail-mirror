package com.codemon.sulrail.feature.auth.application;

import com.codemon.sulrail.feature.auth.application.command.VerifyCodeCommand;
import com.codemon.sulrail.feature.auth.application.result.IssueCodeResult;
import com.codemon.sulrail.feature.auth.application.result.ReissueTokenResult;
import com.codemon.sulrail.feature.auth.domain.BlackAccessToken;
import com.codemon.sulrail.feature.auth.domain.RefreshToken;
import com.codemon.sulrail.feature.auth.domain.VerificationCode;
import com.codemon.sulrail.feature.auth.domain.VerifiedMember;
import com.codemon.sulrail.feature.auth.persistence.BlackAccessTokenRepository;
import com.codemon.sulrail.feature.auth.persistence.RefreshTokenRepository;
import com.codemon.sulrail.feature.auth.persistence.VerificationCodeRepository;
import com.codemon.sulrail.feature.auth.persistence.VerifiedMemberRepository;
import com.codemon.sulrail.feature.auth.util.CodeGenerator;
import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.MemberErrorCode;
import com.codemon.sulrail.external.messaging.application.MessageSender;
import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.member.persistence.MemberRepository;
import com.codemon.sulrail.feature.notification.persistance.FcmTokenRepository;
import com.codemon.sulrail.feature.auth.util.JwtService;
import com.codemon.sulrail.security.application.dto.CustomUserDetails;
import com.codemon.sulrail.security.application.dto.JwtStatus;
import com.codemon.sulrail.security.application.dto.JwtType;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class AuthService {
    private final CodeGenerator codeGenerator;
    private final MessageSender messageSender;
    private final VerificationCodeRepository verificationCodeRepository;
    private final VerifiedMemberRepository verifiedMemberRepository;
    private final JwtService jwtService;
    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final BlackAccessTokenRepository blackAccessTokenRepository;
    private final FcmTokenRepository fcmTokenRepository;

    @Transactional
    public IssueCodeResult issueVerificationCode(String receiverPhone) {
        String code = codeGenerator.generate();
        String content = String.format("설레일 인증코드 [%s]\n타인에게 절대 알리지 마세요.", code);

        Boolean succeed = messageSender.send(receiverPhone, content);

        if (!succeed) {
            return new IssueCodeResult(false);
        }

        VerificationCode verificationCode = new VerificationCode(receiverPhone, code);
        verificationCodeRepository.save(verificationCode);

        return new IssueCodeResult(true);
    }

    @Transactional
    public void verifyCode(VerifyCodeCommand command) {
        VerificationCode code = verificationCodeRepository.findById(command.phone())
                .orElseThrow(() -> new SulrailException(AuthErrorCode.BAD_REQUEST_VERIFICATION));

        if (!code.getCode().equals(command.code())) {
            throw new SulrailException(AuthErrorCode.BAD_REQUEST_VERIFICATION);
        }

        verificationCodeRepository.delete(code);

        VerifiedMember verifiedMember = new VerifiedMember(command.phone(), command.username(), command.password());
        verifiedMemberRepository.save(verifiedMember);
    }

    @Transactional
    public void verifyCodeTrue(VerifyCodeCommand command) {
        VerifiedMember verifiedMember = new VerifiedMember(command.phone(), command.username(), command.password());
        verifiedMemberRepository.save(verifiedMember);
    }

    @Transactional
    public ReissueTokenResult reissueAccessToken(String refreshToken) {
        Long id = validateRefreshToken(refreshToken);

        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new SulrailException(MemberErrorCode.NOT_FOUND_MEMBER_ID, id.toString()));
        CustomUserDetails customUserDetails = CustomUserDetails.from(member);

        String newAccessToken = jwtService.issueAccessToken(customUserDetails);
        String newRefreshToken = jwtService.issueRefreshToken(customUserDetails);
        refreshTokenRepository.save(new RefreshToken(newRefreshToken, member.getId()));

        return new ReissueTokenResult(newAccessToken, newRefreshToken);
    }


    @Transactional
    public void signOut(String accessToken, String refreshToken) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        if (accessToken == null) {
            throw new SulrailException(AuthErrorCode.UNAUTHORIZED_USER);
        }
        blackAccessTokenRepository.save(new BlackAccessToken(accessToken, requesterId));
        refreshTokenRepository.deleteById(refreshToken);
        fcmTokenRepository.deleteAllByMemberId(requesterId);
    }

    private Long validateRefreshToken(String refreshToken) {
        if (refreshToken == null) {
            throw new SulrailException(AuthErrorCode.BAD_REQUEST_NOT_FOUND_REFRESH);
        }

        JwtStatus jwtStatus = jwtService.checkToken(refreshToken, JwtType.REFRESH);
        if (jwtStatus != JwtStatus.VALID) {
            throw new SulrailException(AuthErrorCode.UNAUTHORIZED_USER);
        }

        Long id = jwtService.getIdFromToken(refreshToken, JwtType.REFRESH);

        Optional<RefreshToken> existingRefreshToken = refreshTokenRepository.findById(refreshToken);
        if (existingRefreshToken.isEmpty() || !existingRefreshToken.get().getUserId().equals(id)) {
            throw new SulrailException(AuthErrorCode.BAD_REQUEST_INVALID_REFRESH);
        }

        return id;
    }
}
