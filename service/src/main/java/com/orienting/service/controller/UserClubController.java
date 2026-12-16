package com.orienting.service.controller;

import com.orienting.common.dto.*;
import com.orienting.service.entity.UserEntity;
import com.orienting.service.service.UserClubService;
import jakarta.validation.Valid;
import lombok.Getter;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/users")
@Getter
public class UserClubController {
    private final UserClubService userClubService;
    private final ModelMapper modelMapper;

    public UserClubController(UserClubService userClubService, ModelMapper modelMapper) {
        this.userClubService = userClubService;
        this.modelMapper = modelMapper;
    }

    @PostMapping
    public ResponseEntity<UserDto> addUser(@RequestBody @Valid UserCreationDto userDto) {
        UserEntity user = modelMapper.map(userDto, UserEntity.class);
        UserEntity savedUser = userClubService.createUser(user);

        URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{userId}")
                .buildAndExpand(savedUser.getUserId())
                .toUri();
        UserDto resultUser = modelMapper.map(savedUser, UserDto.class);
        return ResponseEntity.created(uri).body(resultUser);
    }

    @PatchMapping("/update/{id}")
    public ResponseEntity<UserDto> updateUserPatch(@PathVariable("id") Integer id, @RequestBody @Valid UserUpdateDto userDto, Authentication authentication) {
        UserEntity user = userClubService.updateUserByIdPatch(id, modelMapper.map(userDto, UserEntity.class), authentication.getName());
        return ResponseEntity.ok(modelMapper.map(user, UserDto.class));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<UserDto> updateUserPut(@PathVariable("id") Integer id, @RequestBody @Valid UserUpdateDto userDto, Authentication authentication) {
        UserEntity user = userClubService.updateUserByIdPut(id, modelMapper.map(userDto, UserEntity.class), authentication.getName());
        return ResponseEntity.ok(modelMapper.map(user, UserDto.class));
    }

    @PatchMapping("/update")
    public ResponseEntity<UserDto> updateLoggedInUserPatch(@Valid @RequestBody UserUpdateDto newUser, Authentication authentication) {
        UserDto user = modelMapper.map(userClubService.updateMePatch(authentication.getName(), modelMapper.map(newUser, UserEntity.class)), UserDto.class);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/update")
    public ResponseEntity<UserDto> updateLoggedInUserPut(@Valid @RequestBody UserUpdateDto newUser, Authentication authentication) {
        UserDto user = modelMapper.map(userClubService.updateMePut(authentication.getName(), modelMapper.map(newUser, UserEntity.class)), UserDto.class);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/allUsersInClubById/{clubId}")
    public ResponseEntity<List<CompetitorsAndCoachesDto>> getAllUsersInClubById(@PathVariable("clubId") Integer clubId) {
        return ResponseEntity.ok(userClubService.getAllUsersInClubByClubId(clubId).stream().map(user -> modelMapper.map(user, CompetitorsAndCoachesDto.class)).toList());
    }

    @GetMapping("/allCompetitorsInClubById/{clubId}")
    public ResponseEntity<List<CompetitorsAndCoachesDto>> getAllCompetitorsInClubById(@PathVariable("clubId") Integer clubId) {
        return ResponseEntity.ok(userClubService.getAllCompetitorsInClubByClubId(clubId).stream().map(user -> modelMapper.map(user, CompetitorsAndCoachesDto.class)).toList());
    }

    @GetMapping("/allCoachesInClubById/{clubId}")
    public ResponseEntity<List<CompetitorsAndCoachesDto>> getAllCoachesInClubById(@PathVariable("clubId") Integer clubId) {
        return ResponseEntity.ok(userClubService.getAllCoachesInClubByClubId(clubId).stream().map(user -> modelMapper.map(user, CompetitorsAndCoachesDto.class)).toList());
    }

    @GetMapping("/competitorsAndCoaches")
    public ResponseEntity<AllUsersInClubDto> getAllUsersInClub(Authentication authentication) {
        Integer clubId = userClubService.getClubId(authentication);
        AllUsersInClubDto result = new AllUsersInClubDto();
        result.setCompetitors(userClubService.getAllCompetitorsInClubByClubId(clubId).stream().map(coach -> modelMapper.map(coach, CompetitorsAndCoachesDto.class)).collect(Collectors.toSet()));
        result.setCoaches(userClubService.getAllCoachesInClubByClubId(clubId).stream().map(coach -> modelMapper.map(coach, CompetitorsAndCoachesDto.class)).collect(Collectors.toSet()));

        return ResponseEntity.ok(result);
    }

    @GetMapping("/coaches")
    public ResponseEntity<List<CompetitorsAndCoachesDto>> getAllCoachesInClub(Authentication authentication) {
        Integer clubId = userClubService.getClubId(authentication);
        return getAllCoachesInClubById(clubId);
    }

    @GetMapping("/competitors")
    public ResponseEntity<List<CompetitorsAndCoachesDto>> getAllCompetitorsInClub(Authentication authentication) {
        Integer clubId = userClubService.getClubId(authentication);
        return getAllCompetitorsInClubById(clubId);
    }

    @PatchMapping("setCoach/{userId}/{clubId}")
    public ResponseEntity<UserDto> setCoachToClub(@PathVariable("userId") Integer userId, @PathVariable("clubId") Integer clubId) {
        return ResponseEntity.ok(modelMapper.map(userClubService.setCoachToClub(userId, clubId), UserDto.class));
    }

    @PatchMapping("/addClub/{userId}/{clubId}")
    public ResponseEntity<UserDto> addClubToUser(@PathVariable("userId") Integer userId, @PathVariable("clubId") Integer clubId) {
        return ResponseEntity.ok(modelMapper.map(userClubService.addClubToUser(userId, clubId), UserDto.class));
    }

    @PatchMapping("/addClub/{clubId}")
    public ResponseEntity<UserDto> addClubToLoggedInUser(@PathVariable("clubId") Integer clubId, Authentication authentication) {
        return addClubToUser(userClubService.findAuthenticatedUser(authentication.getName()).getUserId(), clubId);
    }
}
