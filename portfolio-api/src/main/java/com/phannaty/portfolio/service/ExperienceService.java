package com.phannaty.portfolio.service;

import com.phannaty.portfolio.model.Experience;
import com.phannaty.portfolio.repository.ExperienceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExperienceService {

    private final ExperienceRepository experienceRepository;

    // GET all — Laravel: Experience::orderBy('sort_order')->get()
    public List<Experience> getAll() {
        return experienceRepository.findAllByOrderBySortOrderAsc();
    }

    // GET one — Laravel: Experience::findOrFail($id)
    public Experience getById(Long id) {
        return experienceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Experience not found"));
    }

    // POST — Laravel: Experience::create($data)
    public Experience create(Experience experience) {
        // Ignore any client-supplied id — otherwise a crafted request could
        // overwrite an existing row instead of creating a new one.
        experience.setId(null);
        return experienceRepository.save(experience);
    }

    // PUT — Laravel: $experience->update($data)
    public Experience update(Long id, Experience updated) {
        Experience existing = getById(id);
        existing.setCompany(updated.getCompany());
        existing.setRole(updated.getRole());
        existing.setPeriodStart(updated.getPeriodStart());
        existing.setPeriodEnd(updated.getPeriodEnd());
        existing.setCurrent(updated.isCurrent());
        existing.setSortOrder(updated.getSortOrder());
        existing.setResponsibilities(updated.getResponsibilities());
        return experienceRepository.save(existing);
    }

    // DELETE — Laravel: $experience->delete()
    public void delete(Long id) {
        experienceRepository.delete(getById(id));
    }
}
