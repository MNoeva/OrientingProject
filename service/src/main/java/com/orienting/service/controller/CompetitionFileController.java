package com.orienting.service.controller;

import com.orienting.service.service.CompetitionFileService;
import com.orienting.service.util.Messages;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping(value = "api/files")
public class CompetitionFileController {
    private final CompetitionFileService competitionFileService;

    @Autowired
    public CompetitionFileController(CompetitionFileService competitionFileService) {
        this.competitionFileService = competitionFileService;
    }


    @PostMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadFiles(@PathVariable("id") Integer competitionId,
                                              @RequestPart("files") List<MultipartFile> files) {
        competitionFileService.uploadFile(competitionId, files);
        return ResponseEntity.ok(Messages.UPLOAD_SUCCESSFULLY);
    }
}
