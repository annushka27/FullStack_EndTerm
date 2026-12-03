package com.autodev.patch;

import com.autodev.execution.RunEntity;
import com.autodev.execution.RunService;
import com.autodev.task.TaskEntity;
import com.autodev.task.TaskRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class PatchService {
    public static final int MAX_OPERATIONS = 25;
    public static final int MAX_VALUE_CHARS = 20_000;
    public static final int MAX_TOTAL_CHARS = 100_000;

    private final PatchRepository patches;
    private final TaskRepository tasks;
    private final RunService runs;
    private final ObjectMapper mapper;

    public PatchService(PatchRepository patches, TaskRepository tasks, RunService runs, ObjectMapper mapper) {
        this.patches = patches;
        this.tasks = tasks;
        this.runs = runs;
        this.mapper = mapper;
    }

    @Transactional
    public PatchEntity generate(UUID runId) {
        RunEntity run = runs.get(runId);
        TaskEntity task = tasks.findByProjectIdOrderByCreatedAtAsc(run.getProjectId()).stream()
                .filter(candidate -> candidate.getExternalId().equals(run.getTaskId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found for run"));
        try {
            JsonNode operations = mapper.readTree(task.getPatchSpecJson());
            validateOperations(operations);
            String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(operations);
            String diff = preview(operations);
            return patches.findByRunId(runId).orElseGet(() -> {
                PatchEntity patch = new PatchEntity();
                patch.setRunId(runId);
                patch.setPatchJson(json);
                patch.setDiffText(diff);
                return patches.save(patch);
            });
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stored task patch is invalid JSON");
        }
    }

    public PatchEntity get(UUID runId) {
        runs.get(runId);
        return patches.findByRunId(runId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patch not generated yet"));
    }

    public JsonNode parseOperations(PatchEntity patch) {
        try {
            return mapper.readTree(patch.getPatchJson());
        } catch (IOException exception) {
            throw new IllegalStateException("Persisted patch JSON is invalid", exception);
        }
    }

    private void validateOperations(JsonNode operations) {
        if (operations == null || !operations.isArray()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Patch must be an array");
        }
        if (operations.size() > MAX_OPERATIONS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Patch exceeds 25 operations");
        }

        int totalChars = 0;
        Set<String> seenPaths = new HashSet<>();
        for (JsonNode operation : operations) {
            String kind = operation.path("op").asText();
            String path = validatePath(operation.path("path").asText(""));
            if (!List.of("add", "replace", "remove").contains(kind)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported operation: " + kind);
            }
            if (!seenPaths.add(path)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate path in patch: " + path);
            }
            if (!kind.equals("remove")) {
                if (!operation.hasNonNull("value") || !operation.get("value").isTextual()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Patch value must be text");
                }
                int valueChars = operation.get("value").asText().length();
                if (valueChars > MAX_VALUE_CHARS) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Per-file patch limit exceeded");
                }
                totalChars += valueChars;
            }
        }
        if (totalChars > MAX_TOTAL_CHARS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Total patch content limit exceeded");
        }
    }

    public static String validatePath(String raw) {
        if (raw == null || raw.isBlank() || raw.startsWith("/") || raw.startsWith("\\")
                || raw.contains("\\") || raw.contains(":")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Patch path must be repository-relative: " + raw);
        }
        try {
            Path path = Path.of(raw).normalize();
            if (path.isAbsolute() || path.startsWith("..") || path.toString().isBlank()
                    || path.toString().equals(".")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Patch path escapes repository: " + raw);
            }
            String firstSegment = path.getName(0).toString().toLowerCase(Locale.ROOT);
            if (Set.of(".git", "target", "node_modules", ".autodev-workspaces").contains(firstSegment)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Protected patch path: " + raw);
            }
            if (path.toString().equals(".env") || path.toString().startsWith(".env/")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Environment files cannot be patched");
            }
            return path.toString().replace('\\', '/');
        } catch (InvalidPathException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid patch path: " + raw);
        }
    }

    private String preview(JsonNode operations) {
        StringBuilder diff = new StringBuilder();
        for (JsonNode operation : operations) {
            String path = validatePath(operation.path("path").asText());
            String kind = operation.path("op").asText();
            diff.append("--- a/").append(path).append('\n');
            diff.append("+++ b/").append(path).append('\n');
            if (kind.equals("remove")) {
                diff.append("- [file removed]\n");
            } else {
                String[] lines = operation.path("value").asText().split("\\R", -1);
                for (String line : lines) {
                    if (!line.isEmpty()) {
                        diff.append('+').append(line).append('\n');
                    }
                }
            }
            diff.append("\\ Preview only; original file context is checked in workspace\n\n");
        }
        return diff.toString();
    }
}
