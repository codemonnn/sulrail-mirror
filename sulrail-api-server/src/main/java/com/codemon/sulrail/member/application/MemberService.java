package com.codemon.sulrail.member.application;

import com.codemon.sulrail.auth.domain.VerifiedMember;
import com.codemon.sulrail.auth.persistence.VerifiedMemberRepository;
import com.codemon.sulrail.infra.file.application.FileStore;
import com.codemon.sulrail.infra.file.application.command.UploadFileCommand;
import com.codemon.sulrail.infra.file.domain.FileType;
import com.codemon.sulrail.member.application.command.CheckUsernameUniquenessCommand;
import com.codemon.sulrail.member.application.command.SignUpCommand;
import com.codemon.sulrail.member.application.result.CheckNicknameUniquenessResult;
import com.codemon.sulrail.member.application.result.CheckUsernameUniquenessResult;
import com.codemon.sulrail.member.application.result.SearchMemberResult;
import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.member.domain.UsernameIdempotentKey;
import com.codemon.sulrail.member.persistence.MemberRepository;
import com.codemon.sulrail.member.persistence.UsernameIdempotentKeyRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class MemberService {
    @Value("${file.path.default-profile}")
    private String DEFAULT_PROFILE_PATH;

    private final MemberRepository memberRepository;
    private final UsernameIdempotentKeyRepository usernameIdempotentKeyRepository;
    private final VerifiedMemberRepository verifiedMemberRepository;
    private final FileStore fileStore;
    private final PasswordEncoder passwordEncoder;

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

        String profilePath = saveProfileImage(command.profile())
                .orElse(DEFAULT_PROFILE_PATH);

        Member member = Member.builder()
                .username(verifiedMember.getUsername())
                .password(passwordEncoder.encode(verifiedMember.getPassword()))
                .phone(verifiedMember.getPhone())
                .name(command.name())
                .nickname(command.nickname())
                .gender(command.gender())
                .birthDate(command.birthDate())
                .profile(profilePath)
                .introduction(command.introduction())
                .mbti(command.mbti())
                .build();

        // TODO: 도메인 불일치로 인한 저장 실패 처리 (닉네임 중복 금지 등)
        memberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public SearchMemberResult searchMember(Long id) {
        // TODO: 커스텀 예외 처리
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new RuntimeException());

        Member member = memberRepository.findByIdWithReceivedReviews(id)
                .orElseThrow(() -> new RuntimeException());

        return SearchMemberResult.from(member, !member.getId().equals(requesterId));
    }

    private Boolean isAlreadyRequest(String key, String username) {
        Optional<UsernameIdempotentKey> usernameIdempotentKey = usernameIdempotentKeyRepository.findById(key);

        if (usernameIdempotentKey.isEmpty()) {
            return false;
        }

        UsernameIdempotentKey usernameIdempotent = usernameIdempotentKey.get();

        if (!usernameIdempotent.getUsername().equals(username)) {
            throw new RuntimeException();
        }
        return true;
    }

    private Optional<String> saveProfileImage(MultipartFile file) {
        if (file == null) {
            return Optional.empty();
        }

        UploadFileCommand.File fileDto = new UploadFileCommand.File(file, "", FileType.PROFILE);
        UploadFileCommand command = new UploadFileCommand(List.of(fileDto));

        List<String> fileNames = fileStore.store(command);

        return Optional.of(fileNames.getFirst());
    }
}
