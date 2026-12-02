package com.tech.wixblog.identity.security;

import com.tech.wixblog.identity.security.jwt.AuthEntryPointJwt;
import com.tech.wixblog.identity.security.jwt.AuthTokenFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class WebSecurityConfig {
    @Autowired
    private UserDetailsService userDetailsService;
    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;

    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter () {
        return new AuthTokenFilter();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider (
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
                                                            ) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager (AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder () {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain (HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .exceptionHandling(
                        exception -> exception.authenticationEntryPoint(unauthorizedHandler))
                .sessionManagement(session -> session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                                               /*
                                                * Always public.
                                                */
                                               .requestMatchers(
                                                       "/auth/**",
                                                       "/v3/api-docs/**",
                                                       "/swagger-ui/**",
                                                       "/swagger-ui.html"
                                                               ).permitAll()
                                               /*
                                                * Stored images are immutable, publicly cacheable
                                                * bytes behind an unguessable UUID key.
                                                */
                                               .requestMatchers(HttpMethod.GET,
                                                                "/media/**").permitAll()
                                               /*
                                                * A user's own account is never public, so the
                                                * "/user/me" matcher is placed ahead of the
                                                * "/user/{id}" one. The id matcher is constrained
                                                * to digits so that it cannot swallow "me".
                                                */
                                               .requestMatchers(HttpMethod.GET,
                                                                "/user/me").authenticated()
                                               .requestMatchers(HttpMethod.GET,
                                                                "/user/{id:[0-9]+}").permitAll()
                                               /*
                                                * Public reading surface for stories, categories
                                                * and tags. Listed before the catch-all
                                                * authenticated rules because matchers are
                                                * evaluated in order.
                                                */
                                               .requestMatchers(HttpMethod.GET,
                                                                "/story",
                                                                "/story/search",
                                                                "/story/slug/*",
                                                                "/story/category/*",
                                                                "/story/tag/*",
                                                                "/category/**",
                                                                "/tag/**").permitAll()
                                               /*
                                                * Everything under /admin is an administrator's
                                                * concern. Enforced by path, not by annotation.
                                                */
                                               .requestMatchers("/admin/**").authenticated()
                                               /*
                                                * The rest of the modules need a signed-in user.
                                                */
                                               .requestMatchers("/user/**",
                                                                "/follow/**",
                                                                "/comment/**",
                                                                "/story/**",
                                                                "/category/**",
                                                                "/tag/**",
                                                                "/tag-suggestion/**",
                                                                "/bookmark/**",
                                                                "/reaction/**",
                                                                "/reaction-type/**").authenticated()
                                               .anyRequest().authenticated()
                                      );
        http.addFilterBefore(authenticationJwtTokenFilter(),
                             UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}