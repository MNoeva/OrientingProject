package com.orienting.service.service;

import com.orienting.common.enums.UserRole;
import com.orienting.service.entity.UserEntity;
import com.orienting.service.exception.InvalidInputException;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.repository.UserRepository;
import com.orienting.service.util.Messages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<UserEntity> getAllUsers(Pageable pageable) {
        Page<UserEntity> users = userRepository.findAll(pageable);
        log.info(Messages.ALL_USERS, pageable.getPageSize(), pageable.getPageNumber());
        return users;
    }

    @Transactional(readOnly = true)
    public UserEntity getUserById(Integer id) {
        log.info(Messages.GETTING_USER_BY_ID, id);
        return userRepository.findById(id).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.USER_NOT_EXIST_BY_ID, id)));
    }

    @Transactional
    public UserEntity createUser(UserEntity user) {
        validateUser(user);
        UserEntity savedUser = userRepository.save(user);
        log.info(Messages.SUCCESSFULLY_USER_CREATION, user.getUserId());
        return savedUser;
    }

    private void validateUser(UserEntity user) {
        if (user == null) {
            throwInvalidInputException(Messages.USER_CANNOT_BE_NULL);
        }

        validateUserFields(user);
        validateUserRole(user.getRole());
        validateUserIfExist(user);
    }

    private void validateUserFields(UserEntity user) {
        validateForEmptyInput(user.getFirstName(), Messages.USER_FIRST_NAME_CANNOT_BE_EMPTY);
        validateForEmptyInput(user.getLastName(), Messages.USER_LAST_NAME_CANNOT_BE_EMPTY);
        validateForEmptyInput(user.getEmail(), Messages.USER_EMAIL_CANNOT_BE_EMPTY);
        validateForEmptyInput(user.getPassword(), Messages.USER_PASSWORD_CANNOT_BE_EMPTY);
        validateForEmptyInput(user.getUcn(), Messages.USER_UCN_CANNOT_BE_EMPTY);
    }

    private void validateUserRole(UserRole role) {
        if (role == null) {
            throwInvalidInputException(Messages.ROLE_IS_MANDATORY);
        }

        if (role != UserRole.COACH && role != UserRole.COMPETITOR) {
            throwInvalidInputException(Messages.COACH_AND_COMPETITION_ROLE);
        }
    }

    private void validateForEmptyInput(String argument, String message) {
        if (argument == null || argument.isBlank()) {
            throwInvalidInputException(message);
        }
    }

    private void validateUserIfExist(UserEntity user) {
        if (userRepository.existsByEmailIgnoreCase(user.getEmail()) || userRepository.existsByUcnIgnoreCase(user.getUcn())) {
            throwInvalidInputException(Messages.USER_ALREADY_EXIST);
        }
    }

    private void throwInvalidInputException(String message) {
        log.error(message);
        throw new InvalidInputException(message);
    }

    @Transactional
    public UserEntity updateUserByIdPatch(Integer id, UserEntity newUser) {
        if (newUser == null) {
            throwInvalidInputException(Messages.USER_CANNOT_BE_NULL);
        }
        UserEntity user = getUserById(id);
        if (newUser.getFirstName() != null) {
            validateForEmptyInput(newUser.getFirstName(), Messages.USER_FIRST_NAME_CANNOT_BE_EMPTY);
        }
        if (newUser.getLastName() != null) {
            validateForEmptyInput(newUser.getLastName(), Messages.USER_LAST_NAME_CANNOT_BE_EMPTY);
        }
        if (newUser.getEmail() != null) {
            validateForEmptyInput(newUser.getEmail(), Messages.USER_EMAIL_CANNOT_BE_EMPTY);
        }
        if (newUser.getPassword() != null) {
            validateForEmptyInput(newUser.getPassword(), Messages.USER_PASSWORD_CANNOT_BE_EMPTY);
        }
        if (newUser.getUcn() != null) {
            validateForEmptyInput(newUser.getUcn(), Messages.USER_UCN_CANNOT_BE_EMPTY);
        }
        if (newUser.getRole() != null) {
            validateUserRole(newUser.getRole());
        }
        validateUniqueUserFields(newUser, id);
        user.updateUserPatch(newUser);
        UserEntity updatedUser = userRepository.save(user);
        log.info(Messages.SUCCESSFULLY_UPDATE_USER, id);
        return updatedUser;
    }

    private void validateUniqueUserFields(UserEntity newUser, Integer userId) {
        if (newUser.getEmail() != null && userRepository.existsByEmailIgnoreCaseAndUserIdNot(newUser.getEmail().trim(), userId)) {
            throwInvalidInputException(Messages.USER_ALREADY_EXIST);
        }

        if (newUser.getUcn() != null && userRepository.existsByUcnIgnoreCaseAndUserIdNot(newUser.getUcn().trim(), userId)) {
            throwInvalidInputException(Messages.USER_ALREADY_EXIST);
        }
    }

    @Transactional
    public UserEntity updateUserByIdPut(Integer id, UserEntity newUser) {
        if (newUser == null) {
            throwInvalidInputException(Messages.USER_CANNOT_BE_NULL);
        }
        UserEntity user = getUserById(id);
        validateUserFields(newUser);
        validateUserRole(newUser.getRole());
        validateUniqueUserFields(newUser, id);
        user.updateUserPut(newUser);
        UserEntity updatedUser = userRepository.save(user);
        log.info(Messages.SUCCESSFULLY_UPDATE_USER, id);
        return updatedUser;
    }

    public void deleteById(Integer id) {
        UserEntity user = getUserById(id);
        userRepository.delete(user);
        log.info(Messages.SUCCESSFULLY_USER_DELETION, id);
    }
}
