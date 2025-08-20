package com.codemon.sulrail.security.util;

import com.codemon.sulrail.security.application.dto.CustomUserDetails;
import com.codemon.sulrail.security.config.CustomAuthenticationToken;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Slf4j
public class UserPrincipalUtil {
    public static Optional<UserDetails> getUserPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        Object userDetails = authentication.getPrincipal();

        if (userDetails instanceof CustomUserDetails customUserDetails) {
            return Optional.of(customUserDetails);
        }

        return Optional.empty();
    }

    public static Optional<Long> getId() {
        CustomAuthenticationToken authenticationToken = (CustomAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        if (authenticationToken == null || !authenticationToken.isAuthenticated()) {
            return Optional.empty();
        }

        Object principal = authenticationToken.getPrincipal();
        if (principal instanceof CustomUserDetails customUserDetails) {
            return Optional.of(customUserDetails.getId());
        }

        return Optional.empty();
    }
}
