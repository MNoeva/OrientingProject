package com.orienting.service.service;

import com.orienting.common.dto.PaginationPairDto;
import com.orienting.service.entity.ClubEntity;
import com.orienting.service.exception.InvalidInputException;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.repository.ClubRepository;
import com.orienting.service.util.Messages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClubService {
    private final ClubRepository clubRepository;

    @Transactional(readOnly = true)
    public PaginationPairDto<ClubEntity> getAllClubs(Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize);
        Page<ClubEntity> clubs = clubRepository.findAll(pageable);
        log.info(Messages.ALL_CLUBS, pageable.getPageSize(), pageable.getPageNumber());
        return new PaginationPairDto<>(clubs.getTotalPages(), clubs.getContent());
    }

    @Transactional(readOnly = true)
    public ClubEntity getClubById(Integer id) {
        log.info(Messages.GETTING_CLUB_BY_ID, id);
        ClubEntity club = clubRepository.findById(id).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.CLUB_NOT_EXIST_BY_ID, id)));
        log.info(Messages.CLUB_NAME, club.getClubName());
        return club;
    }

    @Transactional
    public ClubEntity createClub(ClubEntity club) {
        validateClubForCreation(club);
        club.setClubName(club.getClubName().trim());
        ClubEntity savedClub = clubRepository.save(club);
        log.info(Messages.SUCCESSFULLY_CLUB_CREATION, savedClub.getClubId());
        return savedClub;
    }

    private void validateClubForCreation(ClubEntity club) {
        if (club == null) {
            throwInvalidInputException(Messages.CLUB_CANNOT_BE_NULL);
        }
        validateForEmptyInput(club.getClubName(), Messages.CLUB_NAME_CANNOT_BE_EMPTY);
        validateForEmptyInput(club.getCity(), Messages.CLUB_CITY_CANNOT_BE_EMPTY);

        if (clubRepository.existsByClubNameIgnoreCase(club.getClubName().trim())) {
            throwInvalidInputException(Messages.CLUB_ALREADY_EXIST);
        }
    }

    private void throwInvalidInputException(String message) {
        log.error(message);
        throw new InvalidInputException(message);
    }

    @Transactional
    public ClubEntity updateClubByIdPatch(Integer id, ClubEntity newClub) {
        if (newClub == null) {
            throwInvalidInputException(Messages.CLUB_CANNOT_BE_NULL);
        }
        if (newClub.getClubName() != null) {
            validateForEmptyInput(newClub.getClubName(), Messages.CLUB_NAME_CANNOT_BE_EMPTY);
        }
        if (newClub.getCity() != null) {
            validateForEmptyInput(newClub.getCity(), Messages.CLUB_CITY_CANNOT_BE_EMPTY);
        }
        validateUniqueClubName(newClub.getClubName(), id);
        ClubEntity club = getClubById(id);
        club.updateClub(newClub);
        ClubEntity updatedClub = clubRepository.save(club);
        log.info(Messages.SUCCESSFULLY_CLUB_UPDATE, id);
        return updatedClub;
    }

    private void validateUniqueClubName(String name, Integer id) {
        if (name != null && !name.isBlank()) {
            if (clubRepository.existsByClubNameIgnoreCaseAndClubIdNot(name.trim(), id)) {
                throwInvalidInputException(Messages.CLUB_ALREADY_EXIST);
            }
        }
    }

    @Transactional
    public ClubEntity updateClubByIdPut(Integer id, ClubEntity newClub) {
        if (newClub == null) {
            throwInvalidInputException(Messages.CLUB_CANNOT_BE_NULL);
        }
        validateForEmptyInput(newClub.getClubName(), Messages.CLUB_NAME_CANNOT_BE_EMPTY);
        validateForEmptyInput(newClub.getCity(), Messages.CLUB_CITY_CANNOT_BE_EMPTY);
        validateUniqueClubName(newClub.getClubName(), id);

        ClubEntity club = getClubById(id);
        club.updateClub(newClub);
        ClubEntity updatedClub = clubRepository.save(club);
        log.info(Messages.SUCCESSFULLY_CLUB_UPDATE, id);
        return updatedClub;
    }

    private void validateForEmptyInput(String argument, String message) {
        if (argument == null || argument.isBlank()) {
            throwInvalidInputException(message);
        }
    }

    @Transactional(readOnly = true)
    public void deleteById(Integer id) {
        ClubEntity club = getClubById(id);
        clubRepository.delete(club);
        log.info(Messages.SUCCESSFULLY_CLUB_DELETION, id);
    }

}
