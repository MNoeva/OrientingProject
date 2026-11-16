package com.orienting.service.service;

import com.orienting.service.entity.CompetitionEntity;
import com.orienting.service.entity.UserEntity;
import com.orienting.service.exception.InvalidInputException;
import com.orienting.service.exception.InvalidRoleException;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.repository.CompetitionRepository;
import com.orienting.service.repository.UserRepository;
import com.orienting.service.util.Messages;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.chrono.ChronoLocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@Service
@Getter
@AllArgsConstructor
@Slf4j
public class UserCompetitionService {
    private final UserRepository userRepository;
    private final CompetitionRepository competitionRepository;

    public UserEntity findAuthenticatedUser(String email) {
        return userRepository.findByEmail(email).orElseThrow(() ->
                new NoExistedException(MessageFormat.format(Messages.USER_NOT_EXIST_BY_EMAIL, email)));
    }

    private void validateAccessToUser(UserEntity user, String email) {
        UserEntity authUser = findAuthenticatedUser(email);
        if (authUser.isCoach() && user.isCoach() && !Objects.equals(authUser.getUserId(), user.getUserId())) {
            throwInvalidRoleException(MessageFormat.format(Messages.CANNOT_MANAGE_COACH, user.getUserId()));
        }
        if (authUser.isCoach() && (authUser.getClub() == null || user.getClub() == null)
                || (authUser.getClub() != null && user.getClub() != null && !Objects.equals(authUser.getClub().getClubId(), user.getClub().getClubId()))) {
            throwInvalidRoleException(MessageFormat.format(Messages.CANNOT_MANAGE_USER, user.getUserId()));
        }
    }

    private UserEntity request(UserEntity user, CompetitionEntity competition, String email) {
        validateAccessToUser(user, email);
        if(user.isRequestedInCompetition(competition)) {
            throwInvalidInputException(Messages.USER_HAS_REQUEST);
        }
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        if(LocalDate.now().isAfter(ChronoLocalDate.from(competition.getDeadline()))) {
            throwInvalidInputException(String.format(Messages.CANNOT_REQUEST_PARTICIPATION, competition.getDeadline().format(dateFormatter)));
        }
        if (user.getClub() != null) {
            user.addCompetition(competition);
            return userRepository.save(user);
        } else {
            log.error(Messages.USER_DOES_NOT_BELONG_TO_CLUB);
            throw new NoExistedException(Messages.USER_DOES_NOT_BELONG_TO_CLUB);
        }
    }

    @Transactional
    public UserEntity requestParticipationById(Integer userId, Integer compId, String email) {
        UserEntity user = getUserByUserId(userId);
        CompetitionEntity competition = getCompetitionById(compId);
        return request(user, competition, email);
    }

    @Transactional
    public UserEntity requestParticipationByName(Integer userId, String name, String email) {
        UserEntity user = getUserByUserId(userId);
        CompetitionEntity competition = getCompetitionByName(name);
        return request(user, competition, email);
    }

    @Transactional
    private UserEntity removeParticipant(UserEntity user, CompetitionEntity competition, String email) {
        validateAccessToUser(user, email);
        if(LocalDate.now().isAfter(ChronoLocalDate.from(competition.getDeadline()))) {
            throwInvalidInputException(Messages.CANNOT_REMOVE_PARTICIPATION);
        }
        user.removeCompetition(competition);
        return userRepository.save(user);
    }

    @Transactional
    public UserEntity removeParticipationById(Integer userId, Integer compId, String email) {
        UserEntity user = getUserByUserId(userId);
        CompetitionEntity competition = getCompetitionById(compId);
        return removeParticipant(user, competition, email);
    }

    @Transactional
    public UserEntity removeParticipationByName(Integer userId, String name, String email) {
        UserEntity user = getUserByUserId(userId);
        CompetitionEntity competition = getCompetitionByName(name);
        return removeParticipant(user, competition, email);
    }

    private UserEntity getUserByUserId(Integer userId) {
        log.info(Messages.GETTING_USER_BY_ID, userId);
        return userRepository.findById(userId).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.USER_NOT_EXIST_BY_ID, userId)));
    }

    private CompetitionEntity getCompetitionById(Integer compId) {
        log.info(Messages.GETTING_COMPETITION_BY_ID, compId);
        return competitionRepository.findById(compId).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.COMPETITION_NOT_EXIST_BY_ID, compId)));
    }

    private CompetitionEntity getCompetitionByName(String name) {
        log.info(Messages.GETTING_COMPETITION_BY_NAME, name);
        return competitionRepository.findCompetitionByName(name).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.COMPETITION_NOT_EXIST_BY_NAME, name)));
    }

    private void throwInvalidRoleException(String message) {
        log.error(message);
        throw new InvalidRoleException(message);
    }

    private void throwInvalidInputException(String message) {
        log.error(message);
        throw new InvalidInputException(message);
    }
}
