package com.orienting.service.security;

import com.orienting.service.entity.UserEntity;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.repository.UserRepository;
import com.orienting.service.util.Messages;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UserEntity user = userRepository.findByEmail(email).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.USER_NOT_FOUND, email)));
        return User.withUsername(user.getEmail()).password(user.getPassword()).authorities(String.valueOf(user.getRole())).build();
    }
}
