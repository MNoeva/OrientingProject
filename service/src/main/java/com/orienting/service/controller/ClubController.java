package com.orienting.service.controller;

import com.orienting.common.dto.*;
import com.orienting.service.entity.ClubEntity;
import com.orienting.service.entity.UserEntity;
import com.orienting.service.service.ClubService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/clubs")
public class ClubController {
    private final ClubService clubService;
    private final ModelMapper modelMapper;

    @Autowired
    public ClubController(ClubService clubService, ModelMapper modelMapper) {
        this.clubService = clubService;
        this.modelMapper = modelMapper;
    }

    @GetMapping
    public ResponseEntity<PaginationPairDto<ClubDto>> getAllClubs(@RequestParam(defaultValue = "0") Integer pageNumber, @RequestParam(defaultValue = "10") Integer pageSize) {
        PaginationPairDto<ClubDto> clubs = clubService.getAllClubs(pageNumber, pageSize).map(club -> modelMapper.map(club, ClubDto.class));
        return ResponseEntity.ok(clubs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClubDto> getClubById(@PathVariable("id") Integer id) {
        ClubDto club = modelMapper.map(clubService.getClubById(id), ClubDto.class);
        return ResponseEntity.ok(club);
    }

    @PostMapping
    public ResponseEntity<ClubDto> addClub(@RequestBody @Valid ClubCreateAndUpdateDto clubDto) {
        ClubEntity club = modelMapper.map(clubDto, ClubEntity.class);
        ClubEntity savedClub = clubService.createClub(club);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{clubId}")
                .buildAndExpand(savedClub.getClubId())
                .toUri();
        ClubDto resultClub = modelMapper.map(savedClub, ClubDto.class);
        return ResponseEntity.created(uri).body(resultClub);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ClubDto> updateClubPatch(@PathVariable("id") Integer id, @RequestBody ClubCreateAndUpdateDto clubDto) {
        ClubEntity club = clubService.updateClubByIdPatch(id, modelMapper.map(clubDto, ClubEntity.class));
        return ResponseEntity.ok(modelMapper.map(club, ClubDto.class));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClubDto> updateClubPut(@PathVariable("id") Integer id, @RequestBody @Valid ClubCreateAndUpdateDto clubDto) {
        ClubEntity club = clubService.updateClubByIdPut(id, modelMapper.map(clubDto, ClubEntity.class));
        return ResponseEntity.ok(modelMapper.map(club, ClubDto.class));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClub(@PathVariable("id") Integer id) {
        clubService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/withUsers")
    public ResponseEntity<PaginationPairDto<ClubWithUsersDto>> getAllClubsWithUsers(@RequestParam(defaultValue = "0") Integer pageNumber, @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(clubService.getAllClubs(pageNumber, pageSize).map(this::mapToClubDtoWithUsers));
    }

    private ClubWithUsersDto mapToClubDtoWithUsers(ClubEntity clubEntity) {
        ClubWithUsersDto clubDto = modelMapper.map(clubEntity, ClubWithUsersDto.class);
        Set<CompetitorsAndCoachesDto> competitorsDto = clubEntity.getUsers().stream()
                .filter(UserEntity::isCompetitor)
                .map(userEntity -> modelMapper.map(userEntity, CompetitorsAndCoachesDto.class))
                .collect(Collectors.toSet());
        Set<CompetitorsAndCoachesDto> coachDto = clubEntity.getUsers().stream()
                .filter(UserEntity::isCoach)
                .map(userEntity -> modelMapper.map(userEntity, CompetitorsAndCoachesDto.class))
                .collect(Collectors.toSet());
        clubDto.setCompetitors(competitorsDto);
        clubDto.setCoaches(coachDto);
        return clubDto;
    }

    @GetMapping("/withUsers/{clubId}")
    public ResponseEntity<ClubWithUsersDto> getClubWithUsersById(@PathVariable("clubId") Integer clubId) {
        return ResponseEntity.ok(mapToClubDtoWithUsers(clubService.getClubById(clubId)));
    }

}
