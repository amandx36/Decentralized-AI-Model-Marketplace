package com.aimarketplace.aimarketplace.config;

import com.aimarketplace.aimarketplace.security.jwt.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.http.HttpStatus;
// Marking  this class as a Spring Security configuration
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    // Defines security rules for HTTP requests
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // Disable CSRF (commonly disabled for REST APIs using JWT)
                // CSRF  = cross site request forgery
                .cors(cors -> {})
                .csrf(csrf -> csrf.disable())

                // disable the stateless session dont store the user session
                .sessionManagement(session->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                        )
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                )

                // classifying the which request what to do
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(new AntPathRequestMatcher("/auth/login")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/auth/request-nonce")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/auth/verify")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/auth/refresh")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/test/public")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/test/health")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/health")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/v1/model-uploads", "POST")).authenticated()
                        .requestMatchers(new AntPathRequestMatcher("/api/v1/model-uploads/**")).authenticated()
                        .requestMatchers(new AntPathRequestMatcher("/admin/**")).hasAuthority("ROLE_ADMIN") // for the admin 
                        .anyRequest().authenticated()
                )

                // check jwt if fail than ask the username and password
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);


        // Build and return the security configuration
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
}
