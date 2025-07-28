package com.codemon.sulrail.security.util;

import com.codemon.sulrail.security.application.dto.CustomUserDetails;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        Object userDetails = authentication.getPrincipal();

        if (userDetails instanceof CustomUserDetails customUserDetails) {
            return Optional.of(customUserDetails.getId());
        }

        return Optional.empty();
    }

    public static Optional<String> getRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        Object userDetails = authentication.getPrincipal();

        if (userDetails instanceof CustomUserDetails customUserDetails) {
            return Optional.of(customUserDetails.getRole());
        }
        return Optional.empty();
    }

}
