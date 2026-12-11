package com.orienting.service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class TestController {
    @GetMapping("/")
    public ResponseEntity<Void> checkConnection() {
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
