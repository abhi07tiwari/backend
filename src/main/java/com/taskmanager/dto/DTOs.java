package com.taskmanager.dto;

import com.taskmanager.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// ===== AUTH DTOs =====

public class DTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SignupRequest {
        @NotBlank
        private String name;
        @Email @NotBlank
        private String email;
        @NotBlank @Size(min = 6)
        private String password;
        private User.Role role = User.Role.MEMBER;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {
        @Email @NotBlank
        private String email;
        @NotBlank
        private String password;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthResponse {
        private String token;
        private Long id;
        private String name;
        private String email;
        private User.Role role;
    }

    // ===== PROJECT DTOs =====

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectRequest {
        @NotBlank
        private String name;
        private String description;
        private List<Long> memberIds;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectResponse {
        private Long id;
        private String name;
        private String description;
        private String status;
        private UserSummary owner;
        private List<UserSummary> members;
        private long totalTasks;
        private long completedTasks;
        private LocalDateTime createdAt;
    }

    // ===== TASK DTOs =====

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaskRequest {
        @NotBlank
        private String title;
        private String description;
        private String priority;
        private LocalDate dueDate;
        private Long assigneeId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaskStatusRequest {
        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaskResponse {
        private Long id;
        private String title;
        private String description;
        private String status;
        private String priority;
        private LocalDate dueDate;
        private boolean overdue;
        private Long projectId;
        private String projectName;
        private UserSummary assignee;
        private UserSummary createdBy;
        private LocalDateTime createdAt;
    }

    // ===== DASHBOARD DTO =====

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DashboardStats {
        private long totalProjects;
        private long totalTasks;
        private long todoTasks;
        private long inProgressTasks;
        private long reviewTasks;
        private long doneTasks;
        private long overdueTasks;
        private List<TaskResponse> recentTasks;
    }

    // ===== USER SUMMARY =====

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserSummary {
        private Long id;
        private String name;
        private String email;
        private String role;
    }

    // ===== GENERIC RESPONSE =====

    @Data
    @AllArgsConstructor
    public static class MessageResponse {
        private String message;
    }
}
