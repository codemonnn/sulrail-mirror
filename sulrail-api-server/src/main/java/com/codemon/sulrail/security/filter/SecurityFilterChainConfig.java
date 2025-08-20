package com.codemon.sulrail.security.filter;

import com.codemon.sulrail.feature.auth.persistence.BlackAccessTokenRepository;
import com.codemon.sulrail.feature.auth.util.JwtService;
import com.codemon.sulrail.security.handler.CustomFailureHandler;
import com.codemon.sulrail.security.handler.CustomSuccessHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

@Configuration
public class SecurityFilterChainConfig {
    private static final List<String> publicUrls = List.of(
            "/auth/verify-code", "/auth/issue-code", "/private/auth/verify-code",
            "/auth/token/reissue", "/auth/sign-in/basic",
            "/user/nickname/uniqueness", "/user/sign-up", "/user/username/uniqueness",
            "/region", "/error"
    );

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;
    private final CustomSuccessHandler customSuccessHandler;
    private final CustomFailureHandler customFailureHandler;

    @Autowired
    public SecurityFilterChainConfig(JwtService jwtService, @Value("${jwt.access.header}") String accessName,
                                     UserDetailsService userDetailsService, BlackAccessTokenRepository blackAccessTokenRepository,
                                     CustomSuccessHandler customSuccessHandler, CustomFailureHandler customFailureHandler) {
        this.jwtAuthenticationFilter = new JwtAuthenticationFilter(jwtService, accessName, blackAccessTokenRepository);
        this.userDetailsService = userDetailsService;
        this.customSuccessHandler = customSuccessHandler;
        this.customFailureHandler = customFailureHandler;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain publicSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher(publicUrls.toArray(String[]::new))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sessionManagement ->
                        sessionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http
                .formLogin((formLogin) -> formLogin
                        .failureHandler(customFailureHandler)
                        .successHandler(customSuccessHandler)
                        .loginProcessingUrl("/auth/sign-in/basic")
                ).userDetailsService(userDetailsService);

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain authenticatedSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sessionManagement ->
                        sessionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers(
                "/api-docs/**",
                "/swagger-ui/**",
                "/swagger-ui.html",
                "/ws-connect",
                "/images/**"
        );
    }
}
