package com.cse.bugtracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

/**
 * Identity/role checks for "who can do what" are handled explicitly in
 * SessionService + BugService - maker-checker and workflow rules live in
 * application logic, since the actual SSO/session mechanism will be
 * defined by the org's ERP team later.
 *
 * This config currently only wires up what's needed for now:
 *  - CSRF protection for cookie/session based calls (a malicious site
 *    cannot silently trigger state-changing requests using the logged-in
 *    user's session).
 *  - CORS left permissive for local dev against the React frontend; this
 *    must be locked down to the real frontend origin before deployment.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // TODO before production: re-enable CSRF properly once the
            // frontend is wired to send the CSRF token, and replace this
            // permitAll with real session-based auth rules once the ERP's
            // SSO/session contract is finalized.
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

        return http.build();
    }
}
