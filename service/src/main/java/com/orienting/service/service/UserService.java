package com.orienting.service.service;

import com.orienting.common.dto.PaginationPairDto;
import com.orienting.common.enums.UserRole;
import com.orienting.service.entity.ClubEntity;
import com.orienting.service.entity.CompetitionEntity;
import com.orienting.service.entity.UserEntity;
import com.orienting.service.exception.InvalidInputException;
import com.orienting.service.exception.InvalidRoleException;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.repository.UserRepository;
import com.orienting.service.util.Messages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public PaginationPairDto<UserEntity> getAllUsers(Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<UserEntity> users = userRepository.findAll(pageable);
        log.info(Messages.ALL_USERS, pageable.getPageSize(), pageable.getPageNumber());
        return new PaginationPairDto<>(users.getTotalPages(), users.getContent());
    }

    @Transactional(readOnly = true)
    public UserEntity getUserById(Integer id) {
        log.info(Messages.GETTING_USER_BY_ID, id);
        return userRepository.findById(id).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.USER_NOT_EXIST_BY_ID, id)));
    }

    @Transactional
    public UserEntity createUser(UserEntity user) {
        validateUser(user);
        validateForEmptyInput(user.getUcn(), Messages.USER_UCN_CANNOT_BE_EMPTY);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        UserEntity savedUser = userRepository.save(user);
        log.info(Messages.SUCCESSFULLY_USER_CREATION, savedUser.getUserId());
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
    }

    private void validateUserRole(UserRole role) {
        if (role == null) {
            throwInvalidInputException(Messages.ROLE_IS_MANDATORY);
        }
        if (role != UserRole.COACH && role != UserRole.COMPETITOR && role != UserRole.ADMIN) {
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
    public UserEntity updateUserByIdPatch(Integer id, UserEntity newUser, String email) {
        if (newUser == null) {
            throwInvalidInputException(Messages.USER_CANNOT_BE_NULL);
        }
        UserEntity user = getUserById(id);
        validateAccessUserForUpdate(user, email, newUser);
        validateUserInputPatchUpdating(newUser);
        validateUniqueUserFields(newUser, id);
        user.updateUserPatch(newUser);
        UserEntity updatedUser = userRepository.save(user);
        log.info(Messages.SUCCESSFULLY_UPDATE_USER, id);
        return updatedUser;
    }

    private void validateUserInputPatchUpdating(UserEntity newUser) {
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
            newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
        }
        if (newUser.getUcn() != null) {
            validateForEmptyInput(newUser.getUcn(), Messages.USER_UCN_CANNOT_BE_EMPTY);
        }
        if (newUser.getRole() != null) {
            validateUserRole(newUser.getRole());
        }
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
    public UserEntity updateUserByIdPut(Integer id, UserEntity newUser, String email) {
        if (newUser == null) {
            throwInvalidInputException(Messages.USER_CANNOT_BE_NULL);
        }
        UserEntity user = getUserById(id);
        validateAccessUserForUpdate(user, email, newUser);
        validateUserFields(newUser);
        validateUserRole(newUser.getRole());
        validateUniqueUserFields(newUser, id);
        newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
        user.updateUserPut(newUser);
        UserEntity updatedUser = userRepository.save(user);
        log.info(Messages.SUCCESSFULLY_UPDATE_USER, id);
        return updatedUser;
    }

    private void validateAccessUserForUpdate(UserEntity user, String email, UserEntity newUser) {
        UserEntity authUser = findAuthenticatedUser(email);
        if (authUser.isCoach() && user.isCoach() && !Objects.equals(authUser.getUserId(), user.getUserId())) {
            throwInvalidRoleException(Messages.CANNOT_UPDATE_COACH);
        }
        if (authUser.isCoach() && (authUser.getClub() == null || user.getClub() == null)
                || (authUser.getClub() != null && user.getClub() != null && !Objects.equals(authUser.getClub().getClubId(), user.getClub().getClubId()))) {
            log.error(Messages.CANNOT_UPDATE_USER_BY_GIVEN_ID);
            throw new NoExistedException(Messages.CANNOT_UPDATE_USER_BY_GIVEN_ID);
        }
    }

    public void deleteById(Integer id, String email) {
        UserEntity user = getUserById(id);
        validateAccessUserForDeletion(user, email);
        userRepository.delete(user);
        log.info(Messages.SUCCESSFULLY_USER_DELETION, id);
    }

    private void validateAccessUserForDeletion(UserEntity user, String email) {
        UserEntity authUser = findAuthenticatedUser(email);
        if (Objects.equals(user.getUserId(), authUser.getUserId())) {
            throwInvalidInputException(Messages.CANNOT_DELETE_YOURSELF);
        }
        if (authUser.isCoach() && user.isCoach()) {
            throwInvalidRoleException(MessageFormat.format(Messages.CANNOT_DELETE_COACH_BY_ID, user.getUserId()));
        }
        if (authUser.isCoach() && (authUser.getClub() == null || user.getClub() == null)
                || (authUser.getClub() != null && user.getClub() != null && !Objects.equals(authUser.getClub().getClubId(), user.getClub().getClubId()))) {
            throwInvalidRoleException(MessageFormat.format(Messages.CANNOT_DELETE_USER_BY_ID, user.getUserId()));
        }
    }

    public UserEntity findAuthenticatedUser(String email) {
        return findByEmail(email);
    }


    public UserEntity findByEmail(String email) {
        log.info(Messages.GETTING_USER_BY_EMAIL, email);
        return userRepository.findByEmail(email).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.USER_NOT_FOUND, email)));
    }

    public List<UserEntity> getAllCoaches() {
        log.info(Messages.GETTING_ALL_COACHES);
        return userRepository.findAll().stream()
                .filter(UserEntity::isCoach).toList();
    }

    public List<UserEntity> getAllCompetitors() {
        log.info(Messages.GETTING_ALL_COMPETITORS);
        return userRepository.findAll().stream()
                .filter(UserEntity::isCompetitor).toList();
    }

    public List<UserEntity> getCoachesByUserId(Integer userId) {
        UserEntity user = getUserById(userId);
        ClubEntity club = user.getClub();
        if (club == null) {
            throwInvalidInputException(Messages.USER_DOES_NOT_BELONG_TO_CLUB);
        }
        if (user.isCoach()) {
            throw new InvalidRoleException(Messages.USER_MUST_BE_COMPETITOR);
        }
        log.info(Messages.GETTING_ALL_COACHES_BY_USER_ID, userId);
        return club.getUsers().stream().filter(UserEntity::isCoach).toList();
    }

    public List<CompetitionEntity> getCompetitionsByUserId(Integer userId) {
        UserEntity user = getUserById(userId);
        log.info(Messages.GETTING_ALL_COMPETITIONS_BY_USER_ID, userId);
        return user.getCompetitions().stream().toList();
    }

    public UserEntity leftClub(Integer userId) {
        UserEntity user = getUserById(userId);
        if (user.getClub() != null) {
            log.info(Messages.USER_LEFT_CLUB, userId, user.getClub().getClubName());
            user.setClub(null);
            return userRepository.save(user);
        } else {
            log.error(Messages.USER_DOES_NOT_BELONG_TO_CLUB);
            throw new NoExistedException(Messages.USER_DOES_NOT_BELONG_TO_CLUB);
        }
    }

    public UserEntity makeCoach(Integer userId) {
        UserEntity user = getUserById(userId);
        if (user.isCoach()) {
            throwInvalidRoleException(Messages.COMPETITOR_ROLE);
        }
        user.setRole(UserRole.COACH);
        return userRepository.save(user);
    }

    public UserEntity removeCoach(Integer userId) {
        UserEntity user = getUserById(userId);
        if (user.isCompetitor()) {
            throwInvalidRoleException(Messages.COACH_ROLE);
        }
        user.setRole(UserRole.COMPETITOR);
        return userRepository.save(user);
    }

    private void throwInvalidRoleException(String message) {
        log.error(message);
        throw new InvalidRoleException(message);
    }

    @Transactional
    public UserEntity updateMePatch(String email, UserEntity newUser) {
        UserEntity user = findAuthenticatedUser(email);
        if (newUser.getRole() != null && newUser.getRole() != user.getRole()) {
            throwInvalidRoleException(Messages.CANNOT_CHANGE_ROLE);
        }
        return updateUserByIdPatch(user.getUserId(), newUser, email);
    }

    @Transactional
    public UserEntity updateMePut(String email, UserEntity newUser) {
        UserEntity user = findAuthenticatedUser(email);
        if (newUser.getRole() != null && newUser.getRole() != user.getRole()) {
            throwInvalidRoleException(Messages.CANNOT_CHANGE_ROLE);
        }
        return updateUserByIdPut(user.getUserId(), newUser, email);
    }
}
