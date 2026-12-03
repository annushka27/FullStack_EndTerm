package com.autodev.task;
import com.fasterxml.jackson.databind.JsonNode;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/projects/{projectId}/tasks") public class TaskController {
 private final TaskService service;public TaskController(TaskService s){service=s;}
 @GetMapping public List<TaskEntity> list(@PathVariable UUID projectId){return service.list(projectId);}
 @PostMapping("/import") public List<TaskEntity> importTasks(@PathVariable UUID projectId,@RequestBody JsonNode body){return service.importTasks(projectId,body);}
}
