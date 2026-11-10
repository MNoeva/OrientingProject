package com.orienting.service.service;

import com.orienting.service.entity.ClubEntity;
import com.orienting.service.exception.InvalidInputException;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.repository.ClubRepository;
import com.orienting.service.util.Messages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClubService {
    private final ClubRepository clubRepository;

    public Page<ClubEntity> getAllClubs(Pageable pageable) {
        Page<ClubEntity> clubs = clubRepository.findAll(pageable);
        log.info(Messages.ALL_CLUBS, pageable.getPageSize(), pageable.getPageNumber());
        return clubs;
    }

    public ClubEntity getClubById(Integer id) {
        log.info(Messages.CLUB_BY_ID, id);
        ClubEntity club = clubRepository.findById(id).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.CLUB_NOT_EXIST_BY_ID, id)));
        log.info(Messages.CLUB_NAME, club.getClubName());
        return club;
    }

    public ClubEntity createClub(ClubEntity club) {
        validateClub(club);
        club.setClubName(club.getClubName().trim());
        ClubEntity savedClub = clubRepository.save(club);
        log.info(Messages.SUCCESSFULLY_CLUB_CREATION, savedClub.getClubId());
        return savedClub;
    }

    private void validateClub(ClubEntity club) {
        if (club == null) {
            throwInvalidInputException(Messages.CLUB_CANNOT_BE_NULL);
        }
        validateForEmptyInput(club.getClubName(), Messages.CLUB_NAME_CANNOT_BE_EMPTY);

        if (clubRepository.existsByClubNameIgnoreCase(club.getClubName().trim())) {
            throwInvalidInputException(Messages.CLUB_ALREADY_EXIST);
        }
    }

    private void throwInvalidInputException(String message) {
        log.error(message);
        throw new InvalidInputException(message);
    }

    public ClubEntity updateClubByIdPatch(Integer id, ClubEntity newClub) {
        if (newClub == null) {
            throwInvalidInputException(Messages.CLUB_CANNOT_BE_NULL);
        }
        ClubEntity club = getClubById(id);
        validateUniqueClubName(newClub.getClubName().trim(), id);
        club.updateClub(newClub);
        ClubEntity updatedClub = clubRepository.save(club);
        log.info(Messages.SUCCESSFULLY_CLUB_UPDATE, id);
        return updatedClub;
    }

    private void validateUniqueClubName(String name, Integer id) {
        if (name != null && !name.isBlank()) {
            if (clubRepository.existsByClubNameIgnoreCaseAndClubIdNot(
                    name.trim(), id)) {
                throwInvalidInputException(Messages.CLUB_ALREADY_EXIST);
            }
        }
    }

    public ClubEntity updateClubByIdPut(Integer id, ClubEntity newClub) {
        if (newClub == null) {
            throwInvalidInputException(Messages.CLUB_CANNOT_BE_NULL);
        }
        validateForEmptyInput(newClub.getClubName(), Messages.CLUB_NAME_CANNOT_BE_EMPTY);
        validateForEmptyInput(newClub.getCity(), Messages.CLUB_CITY_CANNOT_BE_EMPTY);

        ClubEntity club = getClubById(id);

        String newName = newClub.getClubName().trim();

        if (clubRepository.existsByClubNameIgnoreCaseAndClubIdNot(newName, id)) {
            throwInvalidInputException(Messages.CLUB_ALREADY_EXIST);
        }

        club.setClubName(newName);
        club.setCity(newClub.getCity().trim());
        ClubEntity updatedClub = clubRepository.save(club);
        log.info(Messages.SUCCESSFULLY_CLUB_UPDATE, id);
        return updatedClub;
    }

    private void validateForEmptyInput(String argument, String message) {
        if (argument == null || argument.isBlank()) {
            throwInvalidInputException(message);
        }
    }

    public void deleteById(Integer id) {
        ClubEntity club = getClubById(id);
        clubRepository.delete(club);
        log.info(Messages.SUCCESSFULLY_CLUB_DELETION, id);
    }

}
