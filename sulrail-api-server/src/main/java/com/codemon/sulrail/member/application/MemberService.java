package com.codemon.sulrail.member.application;

import com.codemon.sulrail.auth.domain.VerifiedMember;
import com.codemon.sulrail.auth.persistence.VerifiedMemberRepository;
import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.FileErrorCode;
import com.codemon.sulrail.exception.code.MemberErrorCode;
import com.codemon.sulrail.infra.file.application.FileStore;
import com.codemon.sulrail.infra.file.application.command.UploadFileCommand;
import com.codemon.sulrail.infra.file.domain.FileType;
import com.codemon.sulrail.member.application.command.CheckUsernameUniquenessCommand;
import com.codemon.sulrail.member.application.command.EditMemberCommand;
import com.codemon.sulrail.member.application.command.EditProfileImageCommand;
import com.codemon.sulrail.member.application.command.SignUpCommand;
import com.codemon.sulrail.member.application.result.CheckNicknameUniquenessResult;
import com.codemon.sulrail.member.application.result.CheckUsernameUniquenessResult;
import com.codemon.sulrail.member.application.result.SearchMemberResult;
import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.member.domain.UsernameIdempotentKey;
import com.codemon.sulrail.member.persistence.MemberRepository;
import com.codemon.sulrail.member.persistence.UsernameIdempotentKeyRepository;
import com.codemon.sulrail.member.application.result.WithdrawMemberResult;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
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

    @Transactional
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

    @Transactional
    public void signUp(SignUpCommand command) {
        // 인증 정보 확인
        VerifiedMember verifiedMember = verifiedMemberRepository.findById(command.phone())
                .orElseThrow(() -> new SulrailException(MemberErrorCode.NOT_FOUND_VERIFICATION));

        // 타인이 점유 중인 유저네임인지 확인
        Optional<UsernameIdempotentKey> optionalKey = usernameIdempotentKeyRepository.findByUsername(verifiedMember.getUsername());
        if (optionalKey.isPresent()) {
            UsernameIdempotentKey key = optionalKey.get();
            if (!key.getKey().equals(command.key())) {
                throw new SulrailException(MemberErrorCode.ALREADY_EXISTS_USERNAME, verifiedMember.getUsername());
            }
        }

        String profilePath = saveProfileImage(command.profile())
                .orElse(DEFAULT_PROFILE_PATH);

        if (memberRepository.findByNicknameAndIsDeletedIsFalse(command.nickname()).isPresent()) {
            throw new SulrailException(MemberErrorCode.ALREADY_EXISTS_NICKNAME, command.nickname());
        }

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

        memberRepository.save(member);
        verifiedMemberRepository.delete(verifiedMember);
    }

    @Transactional(readOnly = true)
    public SearchMemberResult searchMember(Long id) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Member member = memberRepository.findByIdWithReceivedReviews(id)
                .orElseThrow(() -> new SulrailException(MemberErrorCode.NOT_FOUND_MEMBER_ID, id.toString()));

        return SearchMemberResult.from(member, !member.getId().equals(requesterId));
    }

    @Transactional
    public void editMember(EditMemberCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(()-> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Member member = memberRepository.getReferenceById(userId);

        if (!command.nickname().equals(member.getNickname())
                && memberRepository.existsByNickname(command.nickname())) {
            throw new SulrailException(MemberErrorCode.ALREADY_EXISTS_NICKNAME, member.getNickname());
        }
        member.editNickname(command.nickname());
        member.editIntroduction(command.introduction());
        member.editMbti(command.mbti());

    }

    @Value("${file.path.default-profile}")
    private String defaultProfilePath;

    @Transactional
    public boolean editProfileImage(EditProfileImageCommand command) {
        MultipartFile file = command.profileImage();
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(()-> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member member = memberRepository.getReferenceById(userId);

        if (file == null || file.isEmpty()) {
            if (member.getProfile() == null || member.getProfile().isBlank()) {
                member.editProfileImage(defaultProfilePath);
                return true;
            }
            return false;
        }

        String oldPath = member.getProfile();
        String newPath = saveProfileImage(file)
                .orElseThrow(() -> new SulrailException(FileErrorCode.STORE_FAILURE));

        if(oldPath != null && !oldPath.isBlank() && !oldPath.equals(defaultProfilePath)) {
            safeDelete(oldPath);
        }

        member.editProfileImage(newPath);
        return true;
    }

    @Transactional
    public WithdrawMemberResult withdrawMember() {
        Long memberId = UserPrincipalUtil.getId()
                .orElseThrow(()-> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member member = memberRepository.getReferenceById(memberId);

        member.withdrawMember();
        return new WithdrawMemberResult();
    }

    private void safeDelete(String path) {
        if (path == null || path.isBlank()) {
            return;
        }
        try {
            fileStore.delete(path);
        } catch (Exception e) {
            log.warn("Failed to delete file. path={}", path, e);
        }
    }

    private Boolean isAlreadyRequest(String key, String username) {
        Optional<UsernameIdempotentKey> usernameIdempotentKey = usernameIdempotentKeyRepository.findById(key);

        if (usernameIdempotentKey.isEmpty()) {
            return false;
        }

        UsernameIdempotentKey usernameIdempotent = usernameIdempotentKey.get();

        if (!usernameIdempotent.getUsername().equals(username)) {
            throw new SulrailException(MemberErrorCode.BAD_REQUEST_IDEMPOTENT_KEY);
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
