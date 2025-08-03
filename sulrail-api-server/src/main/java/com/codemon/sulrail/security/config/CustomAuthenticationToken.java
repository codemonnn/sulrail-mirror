package com.codemon.sulrail.security.config;

import com.codemon.sulrail.security.application.dto.CustomUserDetails;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;

public class CustomAuthenticationToken extends AbstractAuthenticationToken {
    public CustomAuthenticationToken(Long userId, String nickname, List<GrantedAuthority> authorities) {
        super(authorities);
        super.setAuthenticated(true);
        super.setDetails(CustomUserDetails.of(userId, nickname));
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public String getName() {
        return ((CustomUserDetails) getDetails()).getId().toString();
    }

    @Override
    public Object getPrincipal() {
        return getDetails();
    }
}
