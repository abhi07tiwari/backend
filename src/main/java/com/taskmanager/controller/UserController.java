package com.taskmanager.controller;

import com.taskmanager.dto.DTOs.*;
import com.taskmanager.entity.User;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final ProjectService projectService;

    @GetMapping("/me")
    public ResponseEntity<UserSummary> getMe(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        return ResponseEntity.ok(projectService.toUserSummary(user));
    }

    @GetMapping
    public ResponseEntity<List<UserSummary>> getAllUsers(@AuthenticationPrincipal UserDetails userDetails) {
        List<UserSummary> users = userRepository.findAll().stream()
                .map(projectService::toUserSummary)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }
}
