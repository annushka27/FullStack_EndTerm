package com.autodev.execution;import org.springframework.http.MediaType;import org.springframework.web.bind.annotation.*;import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;import java.util.*;
@RestController public class RunController {private final RunService service;private final RunEventHub hub;public RunController(RunService s,RunEventHub h){service=s;hub=h;}
 @PostMapping("/api/projects/{projectId}/runs")public RunService.StartRunResponse start(@PathVariable UUID projectId,@RequestBody(required=false)Map<String,Object> ignored){return service.startProject(projectId);}
 @GetMapping("/api/projects/{projectId}/runs")public List<RunEntity> list(@PathVariable UUID projectId){return service.listForProject(projectId);}
 @GetMapping("/api/runs/{runId}")public RunEntity get(@PathVariable UUID runId){return service.get(runId);}
 @GetMapping(value="/api/runs/{runId}/events",produces=MediaType.TEXT_EVENT_STREAM_VALUE)public SseEmitter events(@PathVariable UUID runId){return hub.subscribe(runId,service.events(runId));}
}
