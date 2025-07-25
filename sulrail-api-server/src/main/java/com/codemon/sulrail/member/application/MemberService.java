package com.codemon.sulrail.member.application;

import com.codemon.sulrail.member.application.command.CheckUsernameUniquenessCommand;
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
