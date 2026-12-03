package com.autodev.task;
import com.fasterxml.jackson.databind.JsonNode;import org.springframework.stereotype.Component;import java.util.*;
/** Stage 1 structural check; Stage 2 replaces this with JSON Schema validation. */
@Component public class TaskJsonSchemaValidator {public List<String> validate(JsonNode root){if(root==null||!root.isObject()||!root.has("tasks")||!root.get("tasks").isArray())return List.of("Request must contain a tasks array");return List.of();}}
