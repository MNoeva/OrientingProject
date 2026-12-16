package com.orienting.service.service;

import com.orienting.common.dto.AuthenticationResponseDto;
import com.orienting.common.dto.LoginRequestDto;
import com.orienting.service.entity.RefreshTokenEntity;
import com.orienting.service.entity.UserEntity;
import com.orienting.service.security.CustomUserDetailsService;
import com.orienting.service.security.JwtService;
import com.orienting.service.util.Messages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserClubService userClubService;
    private final RefreshTokenService refreshTokenService;
    private final CustomUserDetailsService userDetailsService;

    public UserEntity register(UserEntity user) {
        return userClubService.createUser(user);
    }

    @Transactional
    public AuthenticationResponseDto login(LoginRequestDto request) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        String accessToken = jwtService.generateToken((UserDetails) Objects.requireNonNull(authentication.getPrincipal()));
        UserEntity user = userClubService.findByEmail(request.getEmail());
        String refreshToken = refreshTokenService.createRefreshToken(user);
        log.info(Messages.SUCCESSFULLY_LOGIN);
        return new AuthenticationResponseDto(accessToken, refreshToken, user.getRole());
    }

    @Transactional
    public AuthenticationResponseDto refresh(String rawRefreshToken) {
        RefreshTokenEntity oldToken = refreshTokenService.validateRefreshToken(rawRefreshToken);
        UserEntity user = oldToken.getUser();
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String newAccessToken = jwtService.generateToken(userDetails);
        log.info(Messages.SUCCESSFULLY_REFRESH_TOKEN);
        return new AuthenticationResponseDto(newAccessToken, rawRefreshToken, user.getRole());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        RefreshTokenEntity refreshToken = refreshTokenService.validateRefreshToken(rawRefreshToken);
        refreshTokenService.revokeToken(refreshToken);
        log.info(Messages.SUCCESSFULLY_LOGOUT);
    }
}