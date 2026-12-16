package com.orienting.service.service;

import com.orienting.service.entity.UserEntity;
import com.orienting.service.exception.InvalidInputException;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.repository.UserRepository;
import com.orienting.service.util.Messages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.text.MessageFormat;


@RequiredArgsConstructor
@Slf4j
public class UserCommonService {
    protected final UserRepository userRepository;
    protected final PasswordEncoder passwordEncoder;


    protected void throwInvalidInputException(String message) {
        log.error(message);
        throw new InvalidInputException(message);
    }

    public UserEntity getUserByUserId(Integer userId) {
        log.info(Messages.GETTING_USER_BY_ID, userId);
        return userRepository.findById(userId).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.USER_NOT_EXIST_BY_ID, userId)));
    }

    public UserEntity findByEmail(String email) {
        log.info(Messages.GETTING_USER_BY_EMAIL, email);
        return userRepository.findByEmail(email).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.USER_NOT_FOUND, email)));
    }
}
