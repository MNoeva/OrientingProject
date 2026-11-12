package com.orienting.service.controller;

import com.orienting.common.dto.ClubCreateAndUpdateDto;
import com.orienting.common.dto.ClubDto;
import com.orienting.service.entity.ClubEntity;
import com.orienting.service.service.ClubService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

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
    public ResponseEntity<Page<ClubDto>> getAllClubs(Pageable pageable) {
        Page<ClubDto> clubs = clubService.getAllClubs(pageable).map(club -> modelMapper.map(club, ClubDto.class));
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

    @PatchMapping("{id}")
    public ResponseEntity<ClubDto> updateClubPatch(@PathVariable("id") Integer id, @RequestBody ClubCreateAndUpdateDto clubDto) {
        ClubEntity club = clubService.updateClubByIdPatch(id, modelMapper.map(clubDto, ClubEntity.class));
        return ResponseEntity.ok(modelMapper.map(club, ClubDto.class));
    }

    @PutMapping("{id}")
    public ResponseEntity<ClubDto> updateClubPut(@PathVariable("id") Integer id, @RequestBody @Valid ClubCreateAndUpdateDto clubDto) {
        ClubEntity club = clubService.updateClubByIdPut(id, modelMapper.map(clubDto, ClubEntity.class));
        return ResponseEntity.ok(modelMapper.map(club, ClubDto.class));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClub(@PathVariable("id") Integer id) {
        clubService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}
