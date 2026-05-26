package com.taskmanager.service;

import com.taskmanager.dto.DTOs.*;
import com.taskmanager.entity.Project;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectService projectService;

    public List<TaskResponse> getTasksByProject(Long projectId, User currentUser) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
        return taskRepository.findByProjectId(projectId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TaskResponse createTask(Long projectId, TaskRequest request, User currentUser) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));

        User assignee = null;
        if (request.getAssigneeId() != null) {
            assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignee not found"));
        }

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority() != null ? Task.Priority.valueOf(request.getPriority()) : Task.Priority.MEDIUM)
                .dueDate(request.getDueDate())
                .project(project)
                .assignee(assignee)
                .createdBy(currentUser)
                .status(Task.Status.TODO)
                .build();

        return toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTask(Long taskId, TaskRequest request, User currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getPriority() != null) task.setPriority(Task.Priority.valueOf(request.getPriority()));
        task.setDueDate(request.getDueDate());

        if (request.getAssigneeId() != null) {
            task.setAssignee(userRepository.findById(request.getAssigneeId()).orElse(null));
        } else {
            task.setAssignee(null);
        }

        return toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTaskStatus(Long taskId, String status, User currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
        task.setStatus(Task.Status.valueOf(status));
        return toResponse(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long taskId, User currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
        if (!task.getCreatedBy().getId().equals(currentUser.getId()) && currentUser.getRole() != User.Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }
        taskRepository.delete(task);
    }

    public DashboardStats getDashboard(User currentUser) {
        List<Project> projects;
        if (currentUser.getRole() == User.Role.ADMIN) {
            projects = projectRepository.findAll();
        } else {
            projects = projectRepository.findAllByUser(currentUser);
        }

        List<Long> projectIds = projects.stream().map(Project::getId).collect(Collectors.toList());
        List<Task> allTasks = projectIds.isEmpty() ? List.of() : taskRepository.findByProjectIds(projectIds);
        List<Task> overdue = projectIds.isEmpty() ? List.of() :
                taskRepository.findOverdueTasksByProjects(projectIds, LocalDate.now());

        List<TaskResponse> recent = allTasks.stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(5)
                .map(this::toResponse)
                .collect(Collectors.toList());

        return DashboardStats.builder()
                .totalProjects(projects.size())
                .totalTasks(allTasks.size())
                .todoTasks(allTasks.stream().filter(t -> t.getStatus() == Task.Status.TODO).count())
                .inProgressTasks(allTasks.stream().filter(t -> t.getStatus() == Task.Status.IN_PROGRESS).count())
                .reviewTasks(allTasks.stream().filter(t -> t.getStatus() == Task.Status.REVIEW).count())
                .doneTasks(allTasks.stream().filter(t -> t.getStatus() == Task.Status.DONE).count())
                .overdueTasks(overdue.size())
                .recentTasks(recent)
                .build();
    }

    public TaskResponse toResponse(Task task) {
        boolean overdue = task.getDueDate() != null
                && task.getDueDate().isBefore(LocalDate.now())
                && task.getStatus() != Task.Status.DONE;

        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus().name())
                .priority(task.getPriority().name())
                .dueDate(task.getDueDate())
                .overdue(overdue)
                .projectId(task.getProject().getId())
                .projectName(task.getProject().getName())
                .assignee(task.getAssignee() != null ? projectService.toUserSummary(task.getAssignee()) : null)
                .createdBy(projectService.toUserSummary(task.getCreatedBy()))
                .createdAt(task.getCreatedAt())
                .build();
    }
}
