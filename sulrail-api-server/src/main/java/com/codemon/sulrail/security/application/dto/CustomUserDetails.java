package com.codemon.sulrail.security.application.dto;


import com.codemon.sulrail.member.domain.Member;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class CustomUserDetails implements UserDetails {
    private final Long id;
    private final String username;
    private final String password;
    private final String role;
    private final String nickname;

    public static CustomUserDetails from(Member member) {
        return new CustomUserDetails(
                member.getId(),
                member.getUsername(),
                member.getPassword(),
                "User",
                member.getNickname());
    }

    public static CustomUserDetails of(Long id) {
        return new CustomUserDetails(
                id,
                null,
                null,
                "User",
                null);
    }

    public static CustomUserDetails of(Long id, String nickname) {
        return new CustomUserDetails(
                id,
                null,
                null,
                "User",
                nickname);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        SimpleGrantedAuthority authorize = new SimpleGrantedAuthority(this.role);

        return List.of(authorize);
    }
}
