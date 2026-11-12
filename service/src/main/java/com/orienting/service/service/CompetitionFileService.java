package com.orienting.service.service;

import com.orienting.service.entity.CompetitionEntity;
import com.orienting.service.entity.CompetitionFileEntity;
import com.orienting.service.exception.FileUploadException;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.repository.CompetitionRepository;
import com.orienting.service.util.Messages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompetitionFileService {
//    private final CompetitionFileRepository competitionFileRepository;
    private final CompetitionRepository competitionRepository;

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

