package com.orienting.service.controller;

import com.orienting.common.dto.*;
import com.orienting.service.entity.UserEntity;
import com.orienting.service.service.UserService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/users")
public class UserController {
    private final UserService userService;
    private final ModelMapper modelMapper;

    @Autowired
    public UserController(UserService userService, ModelMapper modelMapper) {
        this.userService = userService;
        this.modelMapper = modelMapper;
    }

    @GetMapping
    public ResponseEntity<PaginationPairDto<UserDto>> getAllUsers(@RequestParam(defaultValue = "0") Integer pageNumber, @RequestParam(defaultValue = "10") Integer pageSize) {
        PaginationPairDto<UserDto> users = userService.getAllUsers(pageNumber, pageSize).map(user -> modelMapper.map(user, UserDto.class));
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable("id") Integer id) {
        UserDto user = modelMapper.map(userService.getUserById(id), UserDto.class);
        return ResponseEntity.ok(user);
    }

    @PostMapping
    public ResponseEntity<UserDto> addUser(@RequestBody @Valid UserCreationDto userDto) {
        UserEntity user = modelMapper.map(userDto, UserEntity.class);
        UserEntity savedUser = userService.createUser(user);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{userId}")
                .buildAndExpand(savedUser.getUserId())
                .toUri();
        UserDto resultUser = modelMapper.map(savedUser, UserDto.class);
        return ResponseEntity.created(uri).body(resultUser);
    }

    @PatchMapping("/update/{id}")
    public ResponseEntity<UserDto> updateUserPatch(@PathVariable("id") Integer id, @RequestBody @Valid UserUpdateDto userDto, Authentication authentication) {
        UserEntity user = userService.updateUserByIdPatch(id, modelMapper.map(userDto, UserEntity.class), authentication.getName());
        return ResponseEntity.ok(modelMapper.map(user, UserDto.class));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<UserDto> updateUserPut(@PathVariable("id") Integer id, @RequestBody @Valid UserUpdateDto userDto, Authentication authentication) {
        UserEntity user = userService.updateUserByIdPut(id, modelMapper.map(userDto, UserEntity.class), authentication.getName());
        return ResponseEntity.ok(modelMapper.map(user, UserDto.class));
    }

    @PatchMapping("/update")
    public ResponseEntity<UserDto> updateLoggedInUserPatch(@Valid @RequestBody UserUpdateDto newUser, Authentication authentication) {
        UserDto user = modelMapper.map(userService.updateMePatch(authentication.getName(), modelMapper.map(newUser, UserEntity.class)), UserDto.class);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/update")
    public ResponseEntity<UserDto> updateLoggedInUserPut(@Valid @RequestBody UserUpdateDto newUser, Authentication authentication) {
        UserDto user = modelMapper.map(userService.updateMePut(authentication.getName(), modelMapper.map(newUser, UserEntity.class)), UserDto.class);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/remove/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Integer id, Authentication authentication) {
        userService.deleteById(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getAuthenticatedUser(Authentication authentication) {
        return getUserById(userService.findByEmail(authentication.getName()).getUserId());
    }

    @GetMapping("/allCoaches")
    public ResponseEntity<List<CompetitorsAndCoachesDto>> getAllCoaches() {
        return ResponseEntity.ok(userService.getAllCoaches().stream().map(user -> modelMapper.map(user, CompetitorsAndCoachesDto.class)).toList());
    }

    @GetMapping("/allCompetitors")
    public ResponseEntity<List<CompetitorsAndCoachesDto>> getAllCompetitors() {
        return ResponseEntity.ok(userService.getAllCompetitors().stream().map(user -> modelMapper.map(user, CompetitorsAndCoachesDto.class)).toList());
    }

    @GetMapping("/withCoaches/{userId}")
    public ResponseEntity<CompetitorsWithCoachesDto> getUsersWithCoaches(@PathVariable("userId") Integer userId) {
        Set<CompetitorsAndCoachesDto> coaches = userService.getCoachesByUserId(userId).stream().map(coach -> modelMapper.map(coach, CompetitorsAndCoachesDto.class)).collect(Collectors.toSet());
        CompetitorsWithCoachesDto user = modelMapper.map(userService.getUserById(userId), CompetitorsWithCoachesDto.class);
        user.setCoaches(coaches);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/withCoaches")
    public ResponseEntity<CompetitorsWithCoachesDto> getLoggedInUserWithCoaches(Authentication authentication) {
        UserEntity user = userService.findByEmail(authentication.getName());
        return getUsersWithCoaches(user.getUserId());
    }

    @GetMapping("/competition/{userId}")
    public ResponseEntity<UsersWithRequestedCompetitionsDto> getUserWithRequestedCompetitions(@PathVariable("userId") Integer userId) {
        Set<CompetitionDto> competitions = userService.getCompetitionsByUserId(userId).stream().map(coach -> modelMapper.map(coach, CompetitionDto.class)).collect(Collectors.toSet());
        UsersWithRequestedCompetitionsDto user = modelMapper.map(userService.getUserById(userId), UsersWithRequestedCompetitionsDto.class);
        user.setCompetitions(competitions);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/competition")
    public ResponseEntity<UsersWithRequestedCompetitionsDto> getLoggedInUserWithRequestedCompetitions(Authentication authentication) {
        UserEntity user = userService.findByEmail(authentication.getName());
        return getUserWithRequestedCompetitions(user.getUserId());
    }

    @GetMapping("/club")
    public ResponseEntity<ClubDto> getLoginUserClub(Authentication authentication) {
        return ResponseEntity.ok(modelMapper.map(userService.findByEmail(authentication.getName()).getClub(), ClubDto.class));
    }

    @PatchMapping("/leftClub/{userId}")
    public ResponseEntity<UserDto> leftClub(@PathVariable("userId") Integer userId) {
        return ResponseEntity.ok(modelMapper.map(userService.leftClub(userId), UserDto.class));
    }

    @PatchMapping("/leftClub")
    public ResponseEntity<UserDto> leftClubLoggedInUser(Authentication authentication) {
        return leftClub(userService.findByEmail(authentication.getName()).getUserId());
    }

    @PatchMapping("/makeCoach/{userId}")
    public ResponseEntity<UserDto> makeCoach(@PathVariable("userId") Integer userId) {
        return ResponseEntity.ok(modelMapper.map(userService.makeCoach(userId), UserDto.class));
    }

    @PatchMapping("/removeCoach/{userId}")
    public ResponseEntity<UserDto> removeCoach(@PathVariable("userId") Integer userId) {
        return ResponseEntity.ok(modelMapper.map(userService.removeCoach(userId), UserDto.class));
    }
}
