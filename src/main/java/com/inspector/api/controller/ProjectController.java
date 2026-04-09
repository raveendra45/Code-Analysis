package com.inspector.api.controller;

import com.inspector.api.dto.response.ProjectResponse;
import com.inspector.api.mapper.ProjectMapper;
import com.inspector.domain.model.Project;
import com.inspector.domain.model.User;
import com.inspector.domain.repository.ProjectRepository;
import com.inspector.exception.ResourceNotFoundException;
import com.inspector.service.upload.UploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final UploadService uploadService;
    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;

    @PostMapping(value = "/upload/zip", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProjectResponse> uploadZip(
            @RequestParam("file") MultipartFile file,
            @RequestParam("name") String name,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User springUser
    ) {
        User user = fetchDomainUser(springUser.getUsername());
        Project project = uploadService.processZipUpload(file, user, name);
        return ResponseEntity.status(HttpStatus.CREATED).body(projectMapper.toDto(project));
    }

    @PostMapping("/upload/github")
    public ResponseEntity<ProjectResponse> processGitHub(
            @RequestParam("url") String githubUrl,
            @RequestParam("name") String name,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User springUser
    ) {
        User user = fetchDomainUser(springUser.getUsername());
        Project project = uploadService.processGitHubUrl(githubUrl, user, name);
        return ResponseEntity.status(HttpStatus.CREATED).body(projectMapper.toDto(project));
    }

    @GetMapping
    public ResponseEntity<Page<ProjectResponse>> listMyProjects(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User springUser,
            Pageable pageable
    ) {
        User user = fetchDomainUser(springUser.getUsername());
        return ResponseEntity.ok(projectRepository.findByUserId(user.getId(), pageable).map(projectMapper::toDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProject(
            @PathVariable UUID id,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User springUser
    ) {
        User user = fetchDomainUser(springUser.getUsername());
        return projectRepository.findByIdAndUserId(id, user.getId())
                .map(projectMapper::toDto)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Project", id.toString()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable UUID id,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User springUser
    ) {
        User user = fetchDomainUser(springUser.getUsername());
        Project project = projectRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Project", id.toString()));
        
        projectRepository.delete(project);
        return ResponseEntity.noContent().build();
    }

    // Helper (In real app, we'd inject a CurrentUser argument resolver)
    private final com.inspector.domain.repository.UserRepository userRepository;
    private User fetchDomainUser(String email) {
        return userRepository.findByEmail(email).orElseThrow();
    }
}
