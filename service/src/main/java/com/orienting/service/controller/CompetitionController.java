package com.orienting.service.controller;

import com.orienting.common.dto.CompetitionCreateAndUpdateDto;
import com.orienting.common.dto.CompetitionDto;
import com.orienting.common.dto.PaginationPairDto;
import com.orienting.common.dto.UserDto;
import com.orienting.service.entity.CompetitionEntity;
import com.orienting.service.service.CompetitionService;
import com.orienting.service.util.Messages;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "api/competitions")
public class CompetitionController {
    private final CompetitionService competitionService;
    private final ModelMapper modelMapper;

    @Autowired
    public CompetitionController(CompetitionService competitionService, ModelMapper modelMapper) {
        this.competitionService = competitionService;
        this.modelMapper = modelMapper;
    }

    @GetMapping
    public ResponseEntity<PaginationPairDto<CompetitionDto>> getAllCompetitions(@RequestParam(defaultValue = "0") Integer pageNumber, @RequestParam(defaultValue = "10") Integer pageSize) {
        PaginationPairDto<CompetitionDto> competitions = competitionService.getAllCompetitions(pageNumber, pageSize).map(competition -> modelMapper.map(competition, CompetitionDto.class));
        return ResponseEntity.ok(competitions);
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<List<CompetitionDto>> getCompetitionByDate(@PathVariable("date") @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate date) {
        List<CompetitionDto> competitions = competitionService.getAllCompetitionsByDate(date).stream().map(competition -> modelMapper.map(competition, CompetitionDto.class)).toList();
        return ResponseEntity.ok(competitions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompetitionDto> getCompetitionById(@PathVariable Integer id) {
        CompetitionDto competition = modelMapper.map(competitionService.getCompetitionById(id), CompetitionDto.class);
        return ResponseEntity.ok(competition);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadCompetitionFiles(@PathVariable Integer id) {
        byte[] zipData = competitionService.downloadCompetitionFiles(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"competition-" + id + ".zip\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(zipData);
    }

    @PostMapping
    public ResponseEntity<CompetitionDto> addCompetition(@RequestPart("competition") @Valid CompetitionCreateAndUpdateDto competitionDto, @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        CompetitionEntity competition = modelMapper.map(competitionDto, CompetitionEntity.class);
        CompetitionEntity savedCompetition = competitionService.createCompetition(competition, files);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{competitionId}")
                .buildAndExpand(savedCompetition.getCompetitionId())
                .toUri();
        CompetitionDto resultCompetition = modelMapper.map(savedCompetition, CompetitionDto.class);
        return ResponseEntity.created(uri).body(resultCompetition);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CompetitionDto> updateCompetitionPatch(@PathVariable("id") Integer id, @RequestPart("competition") CompetitionCreateAndUpdateDto competitionDto, @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        CompetitionEntity competition = competitionService.updateCompetitionByIdPatch(id, modelMapper.map(competitionDto, CompetitionEntity.class), files);
        return ResponseEntity.ok(modelMapper.map(competition, CompetitionDto.class));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CompetitionDto> updateCompetitionPut(@PathVariable("id") Integer id, @RequestPart("competition") @Valid CompetitionCreateAndUpdateDto competitionDto, @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        CompetitionEntity competition = competitionService.updateCompetitionByIdPut(id, modelMapper.map(competitionDto, CompetitionEntity.class), files);
        return ResponseEntity.ok(modelMapper.map(competition, CompetitionDto.class));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCompetition(@PathVariable("id") Integer id) {
        competitionService.deleteCompetition(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/allWithParticipants")
    public ResponseEntity<PaginationPairDto<CompetitionDto>> getAllCompetitionsWithParticipants(@RequestParam(defaultValue = "0") Integer pageNumber, @RequestParam(defaultValue = "10") Integer pageSize) {
        PaginationPairDto<CompetitionDto> competitions = competitionService.getAllCompetitions(pageNumber, pageSize).map(this::mapToCompDtoWithUsers);
        return ResponseEntity.ok(competitions);
    }

    private CompetitionDto mapToCompDtoWithUsers(CompetitionEntity competitionEntity) {
        Set<UserDto> competitorsDto = competitionEntity.getUsers().stream()
                .map(user -> modelMapper.map(user, UserDto.class))
                .collect(Collectors.toSet());

        CompetitionDto competitionDto = modelMapper.map(competitionEntity, CompetitionDto.class);

        competitionDto.setUsers(competitorsDto);
        return competitionDto;
    }

    @GetMapping("/withUsersByCompId/{compId}")
    public ResponseEntity<CompetitionDto> getCompetitionByIdWithParticipants(@PathVariable("compId") Integer compId) {
        CompetitionDto competitionDto = modelMapper.map(competitionService.getCompetitionById(compId), CompetitionDto.class);

        return ResponseEntity.ok(competitionDto);
    }

    @PostMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadFiles(@PathVariable("id") Integer competitionId,
                                              @RequestPart("files") List<MultipartFile> files) {
        competitionService.uploadFile(competitionId, files);
        return ResponseEntity.ok(Messages.UPLOAD_SUCCESSFULLY);
    }
}
