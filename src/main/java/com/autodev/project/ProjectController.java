package com.autodev.project;
import jakarta.validation.Valid;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/projects") public class ProjectController {
 private final ProjectService service;public ProjectController(ProjectService s){service=s;}
 @PostMapping public ProjectEntity create(@Valid @RequestBody CreateProjectRequest r){return service.create(r);}
 @GetMapping public List<ProjectEntity> list(){return service.list();}
 @GetMapping("/{id}") public ProjectEntity get(@PathVariable UUID id){return service.get(id);}
}
