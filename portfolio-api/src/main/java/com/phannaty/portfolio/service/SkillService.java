package com.phannaty.portfolio.service;

import com.phannaty.portfolio.model.SkillCategory;
import com.phannaty.portfolio.repository.SkillCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillCategoryRepository skillCategoryRepository;

    public List<SkillCategory> getAll() {
        return skillCategoryRepository.findAllByOrderBySortOrderAsc();
    }
}
