package com.phannaty.portfolio.service;

import com.phannaty.portfolio.model.Project;
import com.phannaty.portfolio.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;

    public List<Project> getAll() {
        return projectRepository.findAllByOrderBySortOrderAsc();
    }

    public Project getById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    public Project create(Project project) {
        // Ignore any client-supplied id — otherwise a crafted request could
        // overwrite an existing row instead of creating a new one.
        project.setId(null);
        return projectRepository.save(project);
    }

    public Project update(Long id, Project updated) {
        Project existing = getById(id);
        existing.setName(updated.getName());
        existing.setRole(updated.getRole());
        existing.setUrl(updated.getUrl());
        existing.setAppStoreUrl(updated.getAppStoreUrl());
        existing.setPlayStoreUrl(updated.getPlayStoreUrl());
        existing.setPeriod(updated.getPeriod());
        existing.setSortOrder(updated.getSortOrder());
        existing.setStack(updated.getStack());
        existing.setHighlights(updated.getHighlights());
        return projectRepository.save(existing);
    }

    public void delete(Long id) {
        projectRepository.delete(getById(id));
    }
}
