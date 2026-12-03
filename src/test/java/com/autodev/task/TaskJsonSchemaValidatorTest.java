package com.autodev.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TaskJsonSchemaValidatorTest {
    private final TaskJsonSchemaValidator validator = new TaskJsonSchemaValidator();
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void acceptsValidImport() throws Exception {
        var json = mapper.readTree("{\"tasks\":[{\"taskId\":\"TASK-1\",\"title\":\"Add endpoint\",\"description\":\"Add a health endpoint.\",\"priority\":1,\"prerequisites\":[],\"changes\":[]}]}");
        assertThat(validator.validate(json)).isEmpty();
    }

    @Test
    void rejectsBadPriorityAndMissingDescription() throws Exception {
        var json = mapper.readTree("{\"tasks\":[{\"taskId\":\"TASK-2\",\"title\":\"x\",\"priority\":9,\"prerequisites\":[]}]}");
        assertThat(validator.validate(json)).isNotEmpty();
    }

    @Test
    void rejectsUnknownOperation() throws Exception {
        var json = mapper.readTree("{\"tasks\":[{\"taskId\":\"TASK-3\",\"title\":\"Add note\",\"description\":\"Add a note.\",\"priority\":2,\"prerequisites\":[],\"changes\":[{\"op\":\"execute\",\"path\":\"README.md\"}]}]}");
        assertThat(validator.validate(json)).isNotEmpty();
    }
}
