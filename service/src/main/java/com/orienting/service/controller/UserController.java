package com.orienting.service.controller;

import com.orienting.common.dto.*;
import com.orienting.service.entity.UserEntity;
import com.orienting.service.service.UserService;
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
    public ResponseEntity<Page<UserDto>> getAllUsers(Pageable pageable) {
        Page<UserDto> users = userService.getAllUsers(pageable).map(user -> modelMapper.map(user, UserDto.class));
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

    @PatchMapping("{id}")
    public ResponseEntity<UserDto> updateUserPatch(@PathVariable("id") Integer id, @RequestBody @Valid UserUpdateDto userDto) {
        UserEntity user = userService.updateUserByIdPatch(id, modelMapper.map(userDto, UserEntity.class));
        return ResponseEntity.ok(modelMapper.map(user, UserDto.class));
    }

    @PutMapping("{id}")
    public ResponseEntity<UserDto> updateUserPut(@PathVariable("id") Integer id, @RequestBody @Valid UserUpdateDto userDto) {
        UserEntity user = userService.updateUserByIdPut(id, modelMapper.map(userDto, UserEntity.class));
        return ResponseEntity.ok(modelMapper.map(user, UserDto.class));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Integer id) {
        userService.deleteById(id);
        return ResponseEntity.noContent().build();
    }



}
