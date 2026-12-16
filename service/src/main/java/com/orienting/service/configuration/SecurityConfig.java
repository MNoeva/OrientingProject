package com.orienting.service.configuration;

import com.orienting.common.enums.UserRole;
import com.orienting.service.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(auth -> auth
                        .requestMatchers("/").permitAll()
                        .requestMatchers("/api/auth/logout").hasAnyAuthority(UserRole.ADMIN.name(), UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/auth/refresh").hasAnyAuthority(UserRole.ADMIN.name(), UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/auth/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/users").hasAnyAuthority(UserRole.ADMIN.name(), UserRole.COACH.name())
                        .requestMatchers(HttpMethod.POST, "/api/users").hasAnyAuthority(UserRole.ADMIN.name())
                        .requestMatchers("/api/users/me").hasAnyAuthority(UserRole.ADMIN.name(), UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/users/allCoaches").hasAnyAuthority(UserRole.ADMIN.name(), UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/users/allCompetitors").hasAnyAuthority(UserRole.ADMIN.name(), UserRole.COACH.name())
                        .requestMatchers("/api/users/withCoaches/*").hasAuthority(UserRole.ADMIN.name())
                        .requestMatchers("/api/users/withCoaches").hasAuthority(UserRole.COMPETITOR.name())
                        .requestMatchers("/api/users/competition/*").hasAuthority(UserRole.ADMIN.name())
                        .requestMatchers("/api/users/competition").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/users/allUsersInClubById/*").hasAuthority(UserRole.ADMIN.name())
                        .requestMatchers("/api/users/allCompetitorsInClubById/*").hasAuthority(UserRole.ADMIN.name())
                        .requestMatchers("/api/users/allCoachesInClubById/*").hasAuthority(UserRole.ADMIN.name())
                        .requestMatchers("/api/users/competitorsAndCoaches").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/users/coaches").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/users/competitors").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/users/club").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/users/remove/*").hasAnyAuthority(UserRole.ADMIN.name(), UserRole.COACH.name())
                        .requestMatchers("/api/users/update/*").hasAnyAuthority(UserRole.ADMIN.name(), UserRole.COACH.name())
                        .requestMatchers("/api/users/update").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name(), UserRole.ADMIN.name())
                        .requestMatchers("/api/users/leftClub/*").hasAuthority(UserRole.ADMIN.name())
                        .requestMatchers("/api/users/leftClub").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/users/setCoach/*/*").hasAuthority(UserRole.ADMIN.name())
                        .requestMatchers("/api/users/addClub/*/*").hasAuthority(UserRole.ADMIN.name())
                        .requestMatchers("/api/users/addClub/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/users/makeCoach/*").hasAuthority(UserRole.ADMIN.name())
                        .requestMatchers("/api/users/removeCoach/*").hasAuthority(UserRole.ADMIN.name())
                        .requestMatchers("/api/users/*").hasAuthority(UserRole.ADMIN.name())

                        //Clubs:
                        .requestMatchers(HttpMethod.GET, "/api/clubs").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/clubs").hasAnyAuthority(UserRole.ADMIN.name())
                        .requestMatchers("/api/clubs/withUsers").hasAnyAuthority(UserRole.COACH.name(), UserRole.ADMIN.name())
                        .requestMatchers("/api/clubs/withUsers/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.ADMIN.name())
                        .requestMatchers(HttpMethod.GET, "/api/clubs/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.ADMIN.name())
                        .requestMatchers(HttpMethod.PATCH, "/api/clubs/*").hasAnyAuthority(UserRole.ADMIN.name())
                        .requestMatchers(HttpMethod.PUT, "/api/clubs/*").hasAnyAuthority(UserRole.ADMIN.name())
                        .requestMatchers(HttpMethod.DELETE, "/api/clubs/*").hasAnyAuthority(UserRole.ADMIN.name())

                        //Competitions
                        .requestMatchers("/api/competitions/requestById/*/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.ADMIN.name())
                        .requestMatchers("/api/competitions/requestByName/*/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.ADMIN.name())
                        .requestMatchers("/api/competitions/requestById/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/competitions/requestByName/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/competitions/removeById/*/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.ADMIN.name())
                        .requestMatchers("/api/competitions/removeByName/*/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.ADMIN.name())
                        .requestMatchers("/api/competitions/removeById/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers("/api/competitions/removeByName/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name())
                        .requestMatchers(HttpMethod.GET, "/api/competitions").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/competitions/*/download").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/competitions").hasAuthority(UserRole.ADMIN.name())
                        .requestMatchers("/api/competitions/date/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name(), UserRole.ADMIN.name())
                        .requestMatchers("/api/competitions/allWithParticipants").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name(), UserRole.ADMIN.name())
                        .requestMatchers("/api/competitions/withUsersByCompId/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name(), UserRole.ADMIN.name())
                        .requestMatchers(HttpMethod.GET, "/api/competitions/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.COMPETITOR.name(), UserRole.ADMIN.name())
                        .requestMatchers(HttpMethod.PUT, "/api/competitions/*").hasAnyAuthority(UserRole.ADMIN.name())
                        .requestMatchers(HttpMethod.PATCH, "/api/competitions/*").hasAnyAuthority(UserRole.ADMIN.name())
                        .requestMatchers(HttpMethod.DELETE, "/api/competitions/*").hasAnyAuthority(UserRole.ADMIN.name())
                        .requestMatchers(HttpMethod.POST, "/api/competitions/*").hasAnyAuthority(UserRole.COACH.name(), UserRole.ADMIN.name())
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .logout(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) {
        return configuration.getAuthenticationManager();
    }
}
