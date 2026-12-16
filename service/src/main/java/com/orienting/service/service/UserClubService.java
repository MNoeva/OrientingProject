package com.orienting.service.service;

import com.orienting.common.enums.UserRole;
import com.orienting.service.entity.ClubEntity;
import com.orienting.service.entity.UserEntity;
import com.orienting.service.exception.InvalidRoleException;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.repository.ClubRepository;
import com.orienting.service.repository.UserRepository;
import com.orienting.service.util.Messages;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserClubService extends UserCommonService {
    private final ClubRepository clubRepository;

    public UserClubService(UserRepository userRepository, PasswordEncoder passwordEncoder, ClubRepository clubRepository) {
        super(userRepository, passwordEncoder);
        this.clubRepository = clubRepository;
    }

    @Transactional
    public UserEntity createUser(UserEntity user) {
        validateUser(user);
        validateForEmptyInput(user.getUcn(), Messages.USER_UCN_CANNOT_BE_EMPTY);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        setClub(user);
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

    private void validateUserRole(UserRole role) {
        if (role == null) {
            throwInvalidInputException(Messages.ROLE_IS_MANDATORY);
        }
        if (role != UserRole.COACH && role != UserRole.COMPETITOR && role != UserRole.ADMIN) {
            throwInvalidInputException(Messages.COACH_AND_COMPETITION_ROLE);
        }
    }

    private void validateUserIfExist(UserEntity user) {
        if (userRepository.existsByEmailIgnoreCase(user.getEmail()) || userRepository.existsByUcnIgnoreCase(user.getUcn())) {
            throwInvalidInputException(Messages.USER_ALREADY_EXIST);
        }
    }

    private void validateUserFields(UserEntity user) {
        validateForEmptyInput(user.getFirstName(), Messages.USER_FIRST_NAME_CANNOT_BE_EMPTY);
        validateForEmptyInput(user.getLastName(), Messages.USER_LAST_NAME_CANNOT_BE_EMPTY);
        validateForEmptyInput(user.getEmail(), Messages.USER_EMAIL_CANNOT_BE_EMPTY);
        validateForEmptyInput(user.getPassword(), Messages.USER_PASSWORD_CANNOT_BE_EMPTY);
    }

    private void validateForEmptyInput(String argument, String message) {
        if (argument == null || argument.isBlank()) {
            throwInvalidInputException(message);
        }
    }

    private void setClub(UserEntity user) {
        if (user.getClub() != null && user.getClub().getClubId() != null) {
            ClubEntity club = getClubById(user.getClub().getClubId());
            user.setClub(club);
        }
    }

    @Transactional
    public UserEntity updateUserByIdPut(Integer id, UserEntity newUser, String email) {
        if (newUser == null) {
            throwInvalidInputException(Messages.USER_CANNOT_BE_NULL);
        }
        UserEntity user = getUserByUserId(id);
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

    private void validateUniqueUserFields(UserEntity newUser, Integer userId) {
        if (newUser.getEmail() != null && userRepository.existsByEmailIgnoreCaseAndUserIdNot(newUser.getEmail().trim(), userId)) {
            throwInvalidInputException(Messages.USER_ALREADY_EXIST);
        }

        if (newUser.getUcn() != null && userRepository.existsByUcnIgnoreCaseAndUserIdNot(newUser.getUcn().trim(), userId)) {
            throwInvalidInputException(Messages.USER_ALREADY_EXIST);
        }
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

    @Transactional
    public UserEntity updateUserByIdPatch(Integer id, UserEntity newUser, String email) {
        if (newUser == null) {
            throwInvalidInputException(Messages.USER_CANNOT_BE_NULL);
        }
        UserEntity user = getUserByUserId(id);
        validateAccessUserForUpdate(user, email, newUser);
        validateUserInputPatchUpdating(newUser);
        validateUniqueUserFields(newUser, id);
        setClub(newUser);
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

    @Transactional(readOnly = true)
    public Set<UserEntity> getAllUsersInClubByClubId(Integer clubId) {
        ClubEntity club = clubRepository.findById(clubId).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.CLUB_NOT_EXIST_BY_ID, clubId)));
        log.info(Messages.GETTING_ALL_USERS_IN_CLUB, clubId);
        return club.getUsers();
    }

    @Transactional(readOnly = true)
    public Set<UserEntity> getAllCompetitorsInClubByClubId(Integer clubId) {
        log.info(Messages.GETTING_ALL_COMPETITORS_IN_CLUB, clubId);
        return getAllUsersInClubByClubId(clubId).stream().filter(user -> user.getRole() == UserRole.COMPETITOR).collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public Set<UserEntity> getAllCoachesInClubByClubId(Integer clubId) {
        log.info(Messages.GETTING_ALL_COACHES_IN_CLUB, clubId);
        return getAllUsersInClubByClubId(clubId).stream().filter(user -> user.getRole() == UserRole.COACH).collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public Integer getClubId(Authentication authentication) {
        String email = authentication.getName();
        UserEntity user = findByEmail(email);
        ClubEntity club = user.getClub();
        if (club == null) {
            throwInvalidInputException(Messages.USER_DOES_NOT_BELONG_TO_CLUB);
        }
        assert club != null;
        return club.getClubId();
    }

    private ClubEntity getClubById(Integer id) {
        log.info(Messages.GETTING_CLUB_BY_ID, id);
        return clubRepository.findById(id).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.CLUB_NOT_EXIST_BY_ID, id)));
    }

    @Transactional
    public UserEntity setCoachToClub(Integer userId, Integer clubId) {
        UserEntity user = getUserByUserId(userId);

        if (user.isCoach() && user.getClub() != null) {
            throwInvalidInputException(Messages.USER_IS_ALREADY_COACH);
        }
        if (user.isCompetitor()) {
            throwInvalidRoleException(Messages.USER_IS_COMPETITOR);
        }
        user.setClub(getClubById(clubId));
        log.info(Messages.ADD_COACH_TO_CLUB, userId, clubId);
        return userRepository.save(user);
    }

    private void throwInvalidRoleException(String message) {
        log.error(message);
        throw new InvalidRoleException(message);
    }

    @Transactional
    public UserEntity addClubToUser(Integer userId, Integer clubId) {
        UserEntity user = getUserByUserId(userId);
        ClubEntity club = getClubById(clubId);
        if (user.getClub() != null) {
            throwInvalidInputException(Messages.USER_BELONG_TO_CLUB);
        }
        user.setClub(club);
        log.info(Messages.ADD_CLUB_TO_USER, clubId, userId);
        return userRepository.save(user);
    }

    public UserEntity findAuthenticatedUser(String email) {
        return findByEmail(email);
    }

}
