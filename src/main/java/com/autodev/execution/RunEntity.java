package com.autodev.execution;
import jakarta.persistence.*;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="runs") public class RunEntity {
 @Id private UUID id;@Column(nullable=false) private UUID projectId;@Column(nullable=false) private String taskId;@Column(nullable=false) private UUID batchId;@Enumerated(EnumType.STRING)@Column(nullable=false,length=20)private RunStatus status;@Column(nullable=false)private Instant createdAt;private Instant startedAt;private Instant finishedAt;
 @PrePersist void insert(){if(id==null)id=UUID.randomUUID();if(createdAt==null)createdAt=Instant.now();if(status==null)status=RunStatus.QUEUED;}
 public UUID getId(){return id;}public UUID getProjectId(){return projectId;}public void setProjectId(UUID v){projectId=v;}public String getTaskId(){return taskId;}public void setTaskId(String v){taskId=v;}public UUID getBatchId(){return batchId;}public void setBatchId(UUID v){batchId=v;}public RunStatus getStatus(){return status;}public void setStatus(RunStatus v){status=v;}public Instant getCreatedAt(){return createdAt;}public Instant getStartedAt(){return startedAt;}public void setStartedAt(Instant v){startedAt=v;}public Instant getFinishedAt(){return finishedAt;}public void setFinishedAt(Instant v){finishedAt=v;}
}
