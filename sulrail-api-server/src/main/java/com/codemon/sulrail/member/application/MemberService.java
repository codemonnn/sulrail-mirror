package com.codemon.sulrail.member.application;

import com.codemon.sulrail.auth.domain.VerifiedMember;
import com.codemon.sulrail.auth.persistence.VerifiedMemberRepository;
import com.codemon.sulrail.member.application.command.CheckUsernameUniquenessCommand;
import com.codemon.sulrail.member.application.command.SignUpCommand;
import com.codemon.sulrail.member.application.result.CheckNicknameUniquenessResult;
import com.codemon.sulrail.member.application.result.CheckUsernameUniquenessResult;
import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.member.domain.UsernameIdempotentKey;
import com.codemon.sulrail.member.persistence.MemberRepository;
import com.codemon.sulrail.member.persistence.UsernameIdempotentKeyRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class MemberService {
    private final MemberRepository memberRepository;
    private final UsernameIdempotentKeyRepository usernameIdempotentKeyRepository;
    private final VerifiedMemberRepository verifiedMemberRepository;

    public CheckUsernameUniquenessResult checkUsernameUniqueness(CheckUsernameUniquenessCommand command) {
        if (isAlreadyRequest(command.key(), command.username())) {
            return new CheckUsernameUniquenessResult(true);
        }

        Optional<Member> member = memberRepository.findByUsernameAndIsDeletedIsFalse(command.username());
        if (member.isPresent()) {
            return new CheckUsernameUniquenessResult(false);
        }

        usernameIdempotentKeyRepository.save(
                new UsernameIdempotentKey(command.key(), command.username())
        );
        return new CheckUsernameUniquenessResult(true);
    }

    @Transactional(readOnly = true)
    public CheckNicknameUniquenessResult checkNicknameUniqueness(String nickname) {
        Optional<Member> member = memberRepository.findByNicknameAndIsDeletedIsFalse(nickname);
        if (member.isPresent()) {
            return new CheckNicknameUniquenessResult(false);
        }

        return new CheckNicknameUniquenessResult(true);
    }

    public void signUp(SignUpCommand command) {
        // TODO: 커스텀 예외 처리
        VerifiedMember verifiedMember = verifiedMemberRepository.findById(command.phone())
                .orElseThrow(() -> new RuntimeException()); // 인증되지 않았거나 인증이 만료된 요청
        Optional<UsernameIdempotentKey> optionalKey = usernameIdempotentKeyRepository.findByUsername(verifiedMember.getUsername());
        if (optionalKey.isPresent()) {
            UsernameIdempotentKey key = optionalKey.get();
            if (!key.getKey().equals(command.key())) {
                throw new RuntimeException();               // 타인이 점유 중인 Username
            }
        }

        // TODO: 프로필 이미지 S3 업로드 & URL 저장
        Member member = Member.builder()
                .username(verifiedMember.getUsername())
                .password(verifiedMember.getPassword())
                .phone(verifiedMember.getPassword())
                .name(command.name())
                .nickname(command.nickname())
                .gender(command.gender())
                .birthDate(command.birthDate())
                .profile(null)
                .introduction(command.introduction())
                .mbti(command.mbti())
                .build();

        memberRepository.save(member);
    }

    private Boolean isAlreadyRequest(String key, String username) {
        Optional<UsernameIdempotentKey> usernameIdempotentKey = usernameIdempotentKeyRepository.findById(key);

        if (usernameIdempotentKey.isPresent()) {
            UsernameIdempotentKey usernameIdempotent = usernameIdempotentKey.get();

            if (!usernameIdempotent.getUsername().equals(username)) {
                throw new RuntimeException();
            }

            return true;
        }

        return false;
    }
}
