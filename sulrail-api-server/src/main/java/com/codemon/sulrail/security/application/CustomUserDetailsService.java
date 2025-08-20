package com.codemon.sulrail.security.application;

import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.member.persistence.MemberRepository;
import com.codemon.sulrail.security.application.dto.CustomUserDetails;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class CustomUserDetailsService implements UserDetailsService  {
    private final MemberRepository memberRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // TODO: 커스텀 오류 처리
        Member member = memberRepository.findByUsernameAndIsDeletedIsFalse(username)
                .orElseThrow(() -> new RuntimeException());

        return CustomUserDetails.from(member);
    }
}
