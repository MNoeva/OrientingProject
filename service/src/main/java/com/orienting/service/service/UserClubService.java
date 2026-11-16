package com.orienting.service.service;

import com.orienting.common.enums.UserRole;
import com.orienting.service.entity.ClubEntity;
import com.orienting.service.entity.UserEntity;
import com.orienting.service.exception.InvalidInputException;
import com.orienting.service.exception.InvalidRoleException;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.repository.ClubRepository;
import com.orienting.service.repository.UserRepository;
import com.orienting.service.util.Messages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserClubService {
    private final UserRepository userRepository;
    private final ClubRepository clubRepository;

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

    private UserEntity findByEmail(String email) {
        log.info(Messages.GETTING_USER_BY_EMAIL, email);
        return userRepository.findByEmail(email).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.USER_NOT_FOUND, email)));
    }

    private void throwInvalidInputException(String message) {
        log.error(message);
        throw new InvalidInputException(message);
    }

    @Transactional
    private UserEntity getUserByUserId(Integer userId) {
        log.info(Messages.GETTING_USER_BY_ID, userId);
        return userRepository.findById(userId).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.USER_NOT_EXIST_BY_ID, userId)));
    }

    @Transactional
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
            throwInvalidInputException(Messages.USER_DOES_NOT_BELONG_TO_CLUB);
        }
        user.setClub(club);
        log.info(Messages.ADD_CLUB_TO_USER, clubId, userId);
        return userRepository.save(user);
    }

    public UserEntity findAuthenticatedUser(String email) {
        return findByEmail(email);
    }

}
