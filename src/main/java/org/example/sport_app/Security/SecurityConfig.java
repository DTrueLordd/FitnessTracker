package org.example.sport_app.Security;

import lombok.RequiredArgsConstructor;
import org.example.sport_app.JWT.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .anonymous(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/v1/anon/session").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/anon/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/exercises").permitAll()
                        .requestMatchers("/api/v1/workouts/**").hasAnyAuthority("ROLE_TEMP_USER", "ROLE_USER")
                        .requestMatchers(HttpMethod.GET,"/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/tasks/**").hasAnyAuthority("ROLE_TEMP_USER", "ROLE_USER")
                        .requestMatchers(HttpMethod.POST, "/api/tasks/**").hasAnyAuthority("ROLE_TEMP_USER", "ROLE_USER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/users/convert").hasAuthority("ROLE_TEMP_USER")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
