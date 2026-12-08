package com.flatmate.config;

import com.flatmate.repository.UserRepository;
import com.flatmate.security.JwtAuthFilter;
import com.flatmate.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.http.HttpMethod;

@Configuration
public class SecurityConfig {

    private static final String CSP = "default-src 'self'; script-src 'self'; style-src 'self'; "
            + "img-src 'self' data:; frame-ancestors 'none'; base-uri 'self'; form-action 'self'";

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwt, UserRepository users,
                                           @Value("${app.dev-tools:false}") boolean devTools)
            throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .formLogin(f -> f.disable())
            .httpBasic(b -> b.disable())
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(a -> {
                a.requestMatchers("/", "/index.html", "/style.css", "/app.js", "/favicon.ico", "/error").permitAll();
                if (devTools) {
                    a.requestMatchers(PathRequest.toH2Console()).permitAll();
                }
                a.requestMatchers(HttpMethod.GET, "/api/public/**").permitAll();
                a.requestMatchers("/api/auth/**").permitAll();
                a.requestMatchers("/api/admin/**").hasRole("ADMIN");
                a.requestMatchers("/api/**").authenticated();
                a.anyRequest().denyAll();
            })
            .headers(h -> {
                if (devTools) {
                    h.frameOptions(f -> f.sameOrigin());
                } else {
                    h.frameOptions(f -> f.deny());
                    h.contentSecurityPolicy(c -> c.policyDirectives(CSP));
                }
                h.httpStrictTransportSecurity(s -> s.includeSubDomains(true).maxAgeInSeconds(31536000));
                h.referrerPolicy(r -> r.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER));
            })
            .addFilterBefore(new JwtAuthFilter(jwt, users), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}