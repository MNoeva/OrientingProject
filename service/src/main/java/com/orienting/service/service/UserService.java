package com.orienting.service.service;

import com.orienting.common.dto.PaginationPairDto;
import com.orienting.common.enums.UserRole;
import com.orienting.service.entity.ClubEntity;
import com.orienting.service.entity.CompetitionEntity;
import com.orienting.service.entity.UserEntity;
import com.orienting.service.exception.InvalidRoleException;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.repository.UserRepository;
import com.orienting.service.util.Messages;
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
@Slf4j
public class UserService extends UserCommonService {

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        super(userRepository, passwordEncoder);
    }

    @Transactional(readOnly = true)
    public PaginationPairDto<UserEntity> getAllUsers(Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<UserEntity> users = userRepository.findAll(pageable);
        log.info(Messages.ALL_USERS, pageable.getPageSize(), pageable.getPageNumber());
        return new PaginationPairDto<>(users.getTotalPages(), users.getContent());
    }

    public void deleteById(Integer id, String email) {
        UserEntity user = getUserByUserId(id);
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
        UserEntity user = getUserByUserId(userId);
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
        UserEntity user = getUserByUserId(userId);
        log.info(Messages.GETTING_ALL_COMPETITIONS_BY_USER_ID, userId);
        return user.getCompetitions().stream().toList();
    }

    public UserEntity leftClub(Integer userId) {
        UserEntity user = getUserByUserId(userId);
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
        UserEntity user = getUserByUserId(userId);
        if (user.isCoach()) {
            throwInvalidRoleException(Messages.COMPETITOR_ROLE);
        }
        user.setRole(UserRole.COACH);
        return userRepository.save(user);
    }

    public UserEntity removeCoach(Integer userId) {
        UserEntity user = getUserByUserId(userId);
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
}
