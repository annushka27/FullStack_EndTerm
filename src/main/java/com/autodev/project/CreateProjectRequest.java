package com.autodev.project;
import jakarta.validation.constraints.*;
public record CreateProjectRequest(@NotBlank @Size(max=120) String name,@NotBlank @Size(max=500) @Pattern(regexp="https://github\\.com/[^/\\s]+/[^/\\s]+(?:\\.git)?/?",message="must be a GitHub HTTPS repository URL") String repositoryUrl,@NotBlank @Size(max=120) String baseBranch){}
