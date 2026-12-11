package com.orienting.service.service;

import com.orienting.common.dto.PaginationPairDto;
import com.orienting.service.entity.CompetitionEntity;
import com.orienting.service.entity.CompetitionFileEntity;
import com.orienting.service.exception.FileUploadException;
import com.orienting.service.exception.InvalidInputException;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.repository.CompetitionRepository;
import com.orienting.service.util.Messages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RequiredArgsConstructor
@Service
@Slf4j
public class CompetitionService {
    private final CompetitionRepository competitionRepository;

    @Transactional(readOnly = true)
    public PaginationPairDto<CompetitionEntity> getAllCompetitions(Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize);
        Page<CompetitionEntity> competitions = competitionRepository.findAll(pageable);
        log.info(Messages.ALL_COMPETITIONS, pageSize, pageNumber);
        return new PaginationPairDto<>(competitions.getTotalPages(), competitions.getContent());
    }

    @Transactional(readOnly = true)
    public List<CompetitionEntity> getAllCompetitionsByDate(LocalDate date) {
        log.info(Messages.COMPETITION_BY_DATE, date);
        List<CompetitionEntity> competitions = competitionRepository.findAllCompetitionsByDate(date);
        if (competitions.isEmpty()) {
            log.info(Messages.NO_COMPETITIONS_FOUND, date);
            return competitions;
        }
        List<String> competitionNames = competitions.stream().map(CompetitionEntity::getName).toList();
        log.info(Messages.COMPETITION_NAMES, competitionNames);
        return competitions;
    }

    @Transactional(readOnly = true)
    public CompetitionEntity getCompetitionById(Integer id) {
        log.info(Messages.GETTING_COMPETITION_BY_ID, id);
        CompetitionEntity competition = competitionRepository.findById(id).orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.COMPETITION_NOT_EXIST_BY_ID, id)));
        log.info(Messages.COMPETITION_NAME, competition.getName());
        return competition;
    }

    @Transactional(readOnly = true)
    public byte[] downloadCompetitionFiles(Integer competitionId) {

        CompetitionEntity competition = getCompetitionById(competitionId);

        if (competition.getFiles() == null ||
                competition.getFiles().isEmpty()) {
            log.error(Messages.NO_FILES_FOUND);
            throw new NoExistedException(Messages.NO_FILES_FOUND);
        }
        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
             ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream)) {
            for (CompetitionFileEntity file : competition.getFiles()) {
                ZipEntry zipEntry = new ZipEntry(file.getFileName());
                zipOutputStream.putNextEntry(zipEntry);
                zipOutputStream.write(file.getFile());
                zipOutputStream.closeEntry();
            }
            zipOutputStream.finish();
            log.info(Messages.ZIP_FILE_CREATION);

            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            log.error(Messages.ERROR_ZIP_FILE);
            throw new InvalidInputException(Messages.ERROR_ZIP_FILE);
        }
    }

    @Transactional
    public CompetitionEntity createCompetition(CompetitionEntity competition, List<MultipartFile> files) {
        validateCompetition(competition);
        uploadFile(competition, files);
        CompetitionEntity savedCompetition = competitionRepository.save(competition);

        log.info(Messages.SUCCESSFULLY_COMPETITION_CREATION, savedCompetition.getCompetitionId());
        return savedCompetition;
    }

    private void validateCompetition(CompetitionEntity competition) {
        if (competition == null) {
            throwInvalidInputException(Messages.COMPETITION_CANNOT_BE_NULL);
        }

        validateForEmptyInput(competition.getName(), Messages.COMPETITION_NAME_CANNOT_BE_EMPTY);

        if (competitionRepository.existsByNameIgnoreCase(competition.getName().trim())) {
            throwInvalidInputException(Messages.COMPETITION_ALREADY_EXIST);
        }

        validateForEmptyInput(String.valueOf(competition.getDate()), Messages.COMPETITION_DATE_CANNOT_BE_EMPTY);
        validateForEmptyInput(String.valueOf(competition.getDeadline()), Messages.COMPETITION_DEADLINE_CANNOT_BE_EMPTY);
        if (competition.getDate().isBefore(competition.getDeadline().toLocalDate())) {
            throw new InvalidInputException(Messages.DEADLINE_WARNING);
        }
    }

    private void uploadFile(CompetitionEntity competition, List<MultipartFile> multipartFileList) {
        if (multipartFileList == null || multipartFileList.isEmpty()) {
            return;
        }
        for (MultipartFile file : multipartFileList) {
            if (file.isEmpty()) {
                continue;
            }
            try {
                if (fileAlreadyExists(competition, file.getBytes())) {
                    log.info(Messages.FILE_ALREADY_EXIST, file.getOriginalFilename());
                    continue;
                }
                CompetitionFileEntity competitionFile = new CompetitionFileEntity(file.getOriginalFilename(), file.getContentType(), file.getBytes());
                competitionFile.setCompetition(competition);
                competition.getFiles().add(competitionFile);
                log.info(Messages.UPLOADING_FILES, competitionFile.getFileName(), competition.getName());
            } catch (IOException e) {
                String errorMessage = MessageFormat.format(Messages.ERROR_UPLOADING_FILE, competition.getName(), e.getMessage());
                log.error(errorMessage);
                throw new FileUploadException(errorMessage);
            }
        }
        log.info(Messages.UPLOADING_FILES_SUCCESSFULLY, competition.getName());
    }

    private boolean fileAlreadyExists(CompetitionEntity competition, byte[] newFileContent) {
        String newHash = calculateFileHash(newFileContent);
        return competition.getFiles().stream().anyMatch(existingFile -> calculateFileHash(existingFile.getFile()).equals(newHash));
    }

    private String calculateFileHash(byte[] content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content);
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(Messages.UNABLE_TO_CALCULATE_FILE_HASH, e);
        }
    }

    private void throwInvalidInputException(String message) {
        log.error(message);
        throw new InvalidInputException(message);
    }

    @Transactional
    public CompetitionEntity updateCompetitionByIdPatch(Integer id, CompetitionEntity newCompetition, List<MultipartFile> files) {
        if (newCompetition == null) {
            throwInvalidInputException(Messages.COMPETITION_CANNOT_BE_NULL);
        }
        CompetitionEntity competition = getCompetitionById(id);
        competition.updatePatch(newCompetition);
        validateCompetitionDates(competition.getDate(), competition.getDeadline());
        validateUniqueCompetitionName(competition.getName(), id);
        if (files != null) {
            competition.getFiles().clear();
            uploadFile(competition, files);
        }
        CompetitionEntity updatedCompetition = competitionRepository.save(competition);
        log.info(Messages.SUCCESSFULLY_COMPETITION_UPDATE, id);
        return updatedCompetition;
    }

    private void validateUniqueCompetitionName(String name, Integer id) {
        if (name != null && !name.isBlank()) {
            if (competitionRepository.existsByNameIgnoreCaseAndCompetitionIdNot(name.trim(), id)) {
                throwInvalidInputException(Messages.COMPETITION_ALREADY_EXIST);
            }
        }
    }

    @Transactional
    public CompetitionEntity updateCompetitionByIdPut(Integer id, CompetitionEntity newCompetition, List<MultipartFile> files) {
        if (newCompetition == null) {
            throwInvalidInputException(Messages.COMPETITION_CANNOT_BE_NULL);
        }
        validateForEmptyInput(newCompetition.getName(), Messages.COMPETITION_NAME_CANNOT_BE_EMPTY);
        validateCompetitionDates(newCompetition.getDate(), newCompetition.getDeadline());
        CompetitionEntity competition = getCompetitionById(id);
        validateUniqueCompetitionName(newCompetition.getName(), id);
        competition.updatePut(newCompetition);
        competition.getFiles().clear();
        if (files != null) {
            uploadFile(competition, files);
        }
        CompetitionEntity updatedCompetition = competitionRepository.save(competition);
        log.info(Messages.SUCCESSFULLY_COMPETITION_UPDATE, id);
        return updatedCompetition;
    }
    private void validateCompetitionDates(LocalDate date, LocalDateTime deadline) {
        if (date == null) {
            throwInvalidInputException(Messages.COMPETITION_DATE_CANNOT_BE_EMPTY);
        }
        if (deadline == null) {
            throwInvalidInputException(Messages.COMPETITION_DEADLINE_CANNOT_BE_EMPTY);
        }
        if (!deadline.toLocalDate().isBefore(date)) {
            throwInvalidInputException(Messages.DEADLINE_WARNING);
        }
    }

    private void validateForEmptyInput(String argument, String message) {
        if (argument == null || argument.isBlank()) {
            throwInvalidInputException(message);
        }
    }

    @Transactional
    public void deleteCompetition(Integer id) {
        CompetitionEntity competition = getCompetitionById(id);
        competitionRepository.delete(competition);
        log.info(Messages.SUCCESSFULLY_COMPETITION_DELETION, id);
    }

    @Transactional
    public void uploadFile(Integer competitionId, List<MultipartFile> multipartFileList) {
        CompetitionEntity competition = competitionRepository.findById(competitionId). orElseThrow(() -> new NoExistedException(MessageFormat.format(Messages.COMPETITION_NOT_EXIST_BY_ID, competitionId)));
        log.info(Messages.GETTING_COMPETITION_BY_ID, competitionId);
        for(MultipartFile file : multipartFileList) {
            if(file.isEmpty()) {
                continue;
            }
            try {
                CompetitionFileEntity competitionFile = new CompetitionFileEntity(file.getOriginalFilename(), file.getContentType(), file.getBytes());
                competitionFile.setCompetition(competition);
                competition.getFiles().add(competitionFile);
            } catch (IOException e) {
                String errorMessage = MessageFormat.format(Messages.ERROR_UPLOADING_FILE, competitionId, e.getMessage());
                log.error(errorMessage);
                throw new FileUploadException(errorMessage);
            }
        }
        log.info(Messages.UPLOADING_FILES, competitionId);
    }
}
