package com.autodev.project;
import jakarta.persistence.*;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="projects") public class ProjectEntity {
 @Id private UUID id; @Column(nullable=false,length=120) private String name; @Column(nullable=false,length=500) private String repositoryUrl; @Column(nullable=false,length=120) private String baseBranch; @Column(nullable=false) private Instant createdAt;
 @PrePersist void insert(){if(id==null)id=UUID.randomUUID();if(createdAt==null)createdAt=Instant.now();}
 public UUID getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;} public String getRepositoryUrl(){return repositoryUrl;} public void setRepositoryUrl(String v){repositoryUrl=v;} public String getBaseBranch(){return baseBranch;} public void setBaseBranch(String v){baseBranch=v;} public Instant getCreatedAt(){return createdAt;}
}
