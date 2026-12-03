package com.autodev.task;
import com.fasterxml.jackson.databind.JsonNode;import com.networknt.schema.*;import org.springframework.core.io.ClassPathResource;import org.springframework.stereotype.Component;import java.io.*;import java.util.List;
@Component public class TaskJsonSchemaValidator {
 private final JsonSchema schema;
 public TaskJsonSchemaValidator(){try(InputStream in=new ClassPathResource("schemas/tasks.schema.json").getInputStream()){schema=JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012).getSchema(in);}catch(IOException e){throw new IllegalStateException("Could not load tasks JSON Schema",e);}}
 public List<String> validate(JsonNode root){if(root==null)return List.of("Request body is required");return schema.validate(root).stream().map(ValidationMessage::getMessage).sorted().toList();}
}
