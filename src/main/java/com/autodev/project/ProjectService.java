package com.autodev.project;
import org.springframework.http.HttpStatus;import org.springframework.stereotype.Service;import org.springframework.web.server.ResponseStatusException;import java.util.*;
@Service public class ProjectService {
 private final ProjectRepository repo;public ProjectService(ProjectRepository repo){this.repo=repo;}
 public ProjectEntity create(CreateProjectRequest r){ProjectEntity p=new ProjectEntity();p.setName(r.name().trim());String u=r.repositoryUrl().trim();while(u.endsWith("/"))u=u.substring(0,u.length()-1);p.setRepositoryUrl(u);p.setBaseBranch(r.baseBranch().trim());return repo.save(p);}
 public List<ProjectEntity> list(){return repo.findAll();}
 public ProjectEntity get(UUID id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Project not found: "+id));}
}
