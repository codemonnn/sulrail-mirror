package com.codemon.sulrail.security.filter;

import com.codemon.sulrail.security.handler.CustomFailureHandler;
import com.codemon.sulrail.security.handler.CustomSuccessHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class SecurityFilterChainConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;
    private final CustomSuccessHandler customSuccessHandler;
    private final CustomFailureHandler customFailureHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .httpBasic(withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sessionManagement ->
                        sessionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http
                .formLogin((formLogin) -> formLogin
                        .failureHandler(customFailureHandler)
                        .successHandler(customSuccessHandler)
                        .loginProcessingUrl("/auth/sign-in/basic")
                ).userDetailsService(userDetailsService)

                .authorizeHttpRequests(auth -> auth
                                .requestMatchers("/private/auth/verify-code", "/auth/verify-code", "/auth/issue-code", "/user/nickname/uniqueness", "/user/sign-up", "/user/username/uniqueness").permitAll()
                                .requestMatchers("/region").permitAll()
                                .requestMatchers("/error").permitAll()
                                .requestMatchers("/ws-connect").permitAll()
                                .anyRequest().authenticated()
                );


        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers(
                "/api-docs/**",
                "/swagger-ui/**",
                "/swagger-ui.html"
        );
    }
}
